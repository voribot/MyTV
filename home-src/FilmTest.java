package com.github.catvod.spider;
import org.json.*;
import java.util.*;

public final class FilmTest {
    static void check(boolean ok,String label) {
        if(!ok) throw new AssertionError(label);
    }
    public static void main(String[] args) throws Exception {
        JSONArray inputs=new JSONArray(MovieSeed.DATA);
        Map<String,MyTVFilms.Film> m=new LinkedHashMap<String,MyTVFilms.Film>();
        MyTVFilms.collect(m,inputs,MovieSeed.YEAR);
        check(m.size()>=40,"seed lacks accepted films");
        int count=m.size();
        for(String bad:new String[]{"AI漫剧","AI 漫 剧","ＡＩ·漫剧","动态漫画","某片预告片","电影解说","古装短剧","抢先版"}){
            JSONObject x=new JSONObject(inputs.getJSONObject(0).toString());
            x.put("vod_id",12345678).put("vod_name",bad);
            MyTVFilms.collect(m,new JSONArray().put(x),MovieSeed.YEAR);
        }
        for(String type:new String[]{"AI漫剧","国产剧","日韩动漫","伦理片","电影解说","预告片","短片","未知"}){
            JSONObject x=new JSONObject(inputs.getJSONObject(0).toString());
            x.put("vod_id",12345678).put("type_name",type);
            MyTVFilms.collect(m,new JSONArray().put(x),MovieSeed.YEAR);
        }
        check(m.size()==count,"an excluded type or title leaked onto the home screen");
        List<MyTVFilms.Film> all=new ArrayList<MyTVFilms.Film>(m.values());
        JSONObject home=MyTVFilms.home(all);
        check(home.getJSONArray("class").length()==2,"tabs");
        JSONArray cards=home.getJSONArray("list");
        check(cards.length()==20,"card count");
        HashSet<String> ids=new HashSet<String>();
        for(int i=0;i<cards.length();i++){
            JSONObject x=cards.getJSONObject(i);
            check(ids.add(x.getString("vod_id")),"duplicate");
            check(x.getString("vod_remarks").startsWith(i<10?"新片":"人气"),"shelf order");
        }
        for(boolean pop:new boolean[]{false,true}){
            int hits=Integer.MAX_VALUE,year=9999;
            String last=""; int checked=0;
            for(int p=1;p<10;p++){
                JSONArray list=MyTVFilms.page(all,pop,p).getJSONArray("list");
                for(int i=0;i<list.length();i++){
                    MyTVFilms.Film f=m.get(list.getJSONObject(i).getString("vod_id"));
                    check(pop ? f.hits<=hits : f.year<year || (year==f.year && f.updated.compareTo(last)<=0),"order");
                    hits=f.hits; year=f.year; last=f.updated; checked++;
                }
            }
            check(checked==count,"pagination");
        }
        MyTVFilms v=new MyTVFilms();
        check(v.detailContent(Arrays.asList("1&x=2")).equals("{\"list\":[]}"),"bad ID");
        check(v.playerContent("test","file:///example.m3u8",null).equals("{}"),"invalid playback scheme");
        System.out.println("PASS: "+count+" movies, two sorted shelves, 20 distinct posters, blocked types, ID validation");
        if(args.length==0) return;
        String id=cards.getJSONObject(0).getString("vod_id");
        JSONObject detail=new JSONObject(v.detailContent(Collections.singletonList(id))).getJSONArray("list").getJSONObject(0);
        String stream=detail.getString("vod_play_url").split("#")[0].split("\\$")[1];
        JSONObject play=new JSONObject(v.playerContent(detail.getString("vod_play_from"),stream,null));
        check(play.getInt("parse")==0 && play.getString("url").equals(stream),"player result");
        System.out.println("PASS: details/play URL for "+id+" "+detail.getString("vod_name"));
        JSONObject result=new JSONObject(v.searchContent("大明王朝1449",false));
        check(result.getJSONArray("list").length()>0,"search");
        System.out.println("PASS: search");
    }
}
