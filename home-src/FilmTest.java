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
        check(m.size()>=6,"seed lacks accepted films");
        int count=m.size();
        JSONObject allowed=null;
        for(int n=0;n<inputs.length();n++){
            JSONObject x=inputs.getJSONObject(n);
            if(m.containsKey(x.getString("vod_id"))){allowed=x; break;}
        }
        check(allowed!=null,"no approved film");
        for(String bad:new String[]{"峰回尸转","黄眼鬼","黄 眼 鬼","灵异档案","古堡怪谈","鬼影战士","AI漫剧","AI 漫 剧","ＡＩ·漫剧","动态漫画","某片预告片","电影解说","古装短剧","抢先版"}){
            JSONObject x=new JSONObject(allowed.toString());
            x.put("vod_id",12345678).put("vod_name",bad);
            MyTVFilms.collect(m,new JSONArray().put(x),MovieSeed.YEAR);
        }
        for(String type:new String[]{"恐怖片","惊悚片","AI漫剧","国产剧","日韩动漫","伦理片","电影解说","预告片","短片","未知"}){
            JSONObject x=new JSONObject(allowed.toString());
            x.put("vod_id",12345678).put("type_name",type);
            MyTVFilms.collect(m,new JSONArray().put(x),MovieSeed.YEAR);
        }
        for(String field:new String[]{"vod_content","vod_remarks","vod_class","vod_tag","vod_sub"}){
            JSONObject x=new JSONObject(allowed.toString());
            x.put("vod_id",991122).put(field,"动作、恐怖、灵异");
            MyTVFilms.collect(m,new JSONArray().put(x),MovieSeed.YEAR);
        }
        check(m.size()==count,"an excluded type or title leaked onto the home screen");
        List<MyTVFilms.Film> all=new ArrayList<MyTVFilms.Film>(m.values());
        JSONObject home=MyTVFilms.home();
        check(home.getJSONArray("class").length()==8,"tabs");
        JSONArray cards=home.getJSONArray("list");
        HashSet<String> universe=new HashSet<String>();
        for(int day=1;day<=366;day++){
            JSONArray shelf=MyTVFilms.posters(day);
            check(shelf.length()==20,"card count");
            HashSet<String> ids=new HashSet<String>(),themes=new HashSet<String>();
            for(int n=0;n<shelf.length();n++){
                JSONObject item=shelf.getJSONObject(n);
                check(ids.add(item.getString("vod_id")),"duplicate");
                universe.add(item.getString("vod_id"));
                themes.add(item.getString("vod_remarks").split(" · ")[0]);
                check(!item.getString("vod_name").matches(".*(尸|鬼|恐怖|灵异|漫剧|动态漫|惊悚).*"),"unsafe poster");
            }
            check(themes.size()==6,"missing theme");
        }
        check(universe.size()==MyTVFilms.curated().size() && universe.size()>=50,"rotation skipped a film");
        for(int n=0;n<6;n++){
            List<MyTVFilms.Film> films=MyTVFilms.theme(n);
            check(films.size()>=6,"theme too small");
            for(MyTVFilms.Film f:films) check(universe.contains("pick_"+f.id),"not curated");
        }
        check(MyTVFilms.CATALOGUES.size()==8,"provider count");
        Set<String> allowedIds=new HashSet<String>(universe);
        for(MyTVFilms.Film f:all) allowedIds.add("pick_"+f.id);
        for(String provider:MyTVFilms.CATALOGUES.keySet()){
            MyTVFilms client=new MyTVFilms();
            client.init(null,provider);
            JSONObject menu=new JSONObject(client.homeContent(true));
            JSONArray tabs=menu.getJSONArray("class");
            check(tabs.length()==8 && !tabs.toString().matches(".*(恐怖|惊悚|漫剧|灵异).*"),"bad menu");
            for(JSONArray list:new JSONArray[]{menu.getJSONArray("list"),new JSONObject(client.homeVideoContent()).getJSONArray("list")}){
                check(list.length()==20,"empty home");
                for(int i=0;i<list.length();i++){
                    check(universe.contains(list.getJSONObject(i).getString("vod_id")),"unreviewed home");
                }
            }
            for(int t=0;t<tabs.length();t++){
                String key=tabs.getJSONObject(t).getString("type_id");
                JSONArray data=new JSONObject(client.categoryContent(key,"1",false,null)).getJSONArray("list");
                check(data.length()>0,"empty shelf");
                for(int i=0;i<data.length();i++){
                    JSONObject card=data.getJSONObject(i);
                    check(allowedIds.contains(card.getString("vod_id")),"unexpected catalogue item");
                    check(!card.toString().matches(".*(黄眼鬼|峰回尸转|分娩监禁|恐怖|惊悚|灵异|漫剧|动态漫).*"),"unwanted poster");
                }
            }
            check(new JSONObject(client.categoryContent("999","1",false,null)).getJSONArray("list").length()==0,"foreign category");
            check(new JSONObject(client.detailContent(Arrays.asList("pick_98989898"))).getJSONArray("list").length()==0,"foreign pick");
        }
        System.out.println("PASS: all eight sources, both poster methods, eight menus, stale category and ID rejection");
        JSONArray md=new JSONArray(),bf=new JSONArray();
        md.put(new JSONObject().put("vod_id",92854).put("vod_name","持械入宋：第十一季").put("vod_play_url","全集$https://example.invalid/a.m3u8"));
        for(int id:new int[]{1,2,175399}){
            bf.put(new JSONObject().put("vod_id",id).put("vod_name",id==1?"不相关的剧":"持械入宋第六季")
               .put("vod_play_url",id==175399?"1$https://example.invalid/1.m3u8#2$https://example.invalid/2.m3u8":"全集$https://example.invalid/z.m3u8"));
        }
        for(String input:new String[]{"持戒入宋","持械入宋","《持械入宋》","持戒 入宋"}){
            JSONArray res=MyTVFilms.matchSong(input,md,bf);
            check(res.length()==2 && "bf_175399".equals(res.getJSONObject(0).getString("vod_id")),"ranking / alias");
            check(res.getJSONObject(0).getString("vod_name").contains("持械入宋"),"correct title");
        }
        check(MyTVFilms.matchSong("持戒入宋第六季",md,bf).length()==1,"season filter");
        check(MyTVFilms.queryText("大明王朝1449").equals("大明王朝1449"),"unrelated search");
        check(MyTVFilms.matchSong("持戒入宋",new JSONArray(),bf).length()==1,"single source recovery");
        JSONArray[] catalogues={new JSONArray(),new JSONArray()};
        MyTVFilms.fillMissing(catalogues);
        MyTVFilms.fillMissing(catalogues);
        check(catalogues[0].length()==2 && catalogues[1].length()==1,"fallback duplicates");
        JSONArray fallback=MyTVFilms.matchSong("持戒入宋",catalogues[0],catalogues[1]);
        check(fallback.length()==3 && fallback.getJSONObject(0).getString("vod_remarks").contains("缓存目录"),"offline titles");
        for(boolean pop:new boolean[]{false,true}){
            int hits=Integer.MAX_VALUE,year=9999;
            String last=""; int checked=0;
            for(int p=1;p<10;p++){
                JSONArray list=MyTVFilms.page(all,pop,p).getJSONArray("list");
                for(int i=0;i<list.length();i++){
                    MyTVFilms.Film f=m.get(list.getJSONObject(i).getString("vod_id").substring(5));
                    check(pop ? f.hits<=hits : f.year<year || (year==f.year && f.updated.compareTo(last)<=0),"order");
                    hits=f.hits; year=f.year; last=f.updated; checked++;
                }
            }
            check(checked==count,"pagination");
        }
        MyTVFilms v=new MyTVFilms();
        check(v.detailContent(Arrays.asList("1&x=2")).equals("{\"list\":[]}"),"bad ID");
        check(v.playerContent("test","file:///example.m3u8",null).equals("{}"),"invalid playback scheme");
        System.out.println("PASS: "+universe.size()+" picks, 366 daily rotations, aliases, "+count+" movies, two sorted shelves, 20 distinct posters, blocked types, ID validation");
        if(args.length==0) return;
        String id=cards.getJSONObject(0).getString("vod_id");
        JSONObject detail=new JSONObject(v.detailContent(Collections.singletonList(id))).getJSONArray("list").getJSONObject(0);
        check(id.equals(detail.getString("vod_id")),"featured detail key");
        String stream=detail.getString("vod_play_url").split("#")[0].split("\\$")[1];
        JSONObject play=new JSONObject(v.playerContent(detail.getString("vod_play_from"),stream,null));
        check(play.getInt("parse")==0 && play.getString("url").equals(stream),"player result");
        System.out.println("PASS: details/play URL for "+id+" "+detail.getString("vod_name"));
        JSONObject result=new JSONObject(v.searchContent("大明王朝1449",false));
        check(result.getJSONArray("list").length()>0,"search");
        System.out.println("PASS: search 大明王朝1449");
        for(String input:new String[]{"持戒入宋","持械入宋"}){
            JSONArray rows=new JSONObject(v.searchContent(input,false)).getJSONArray("list");
            check(rows.length()>0,"empty results");
            System.out.println(input+" -> "+rows.length()+" results");
            HashSet<String> tested=new HashSet<String>();
            for(int n=0;n<rows.length();n++){
                JSONObject row=rows.getJSONObject(n);
                String key=row.getString("vod_id");
                System.out.println(key+" "+row.getString("vod_name")+" "+row.getString("vod_remarks"));
                if(Arrays.asList("bf_175399","92854","94567").contains(key)){
                    tested.add(key);
                    if(input.contains("戒")){
                        JSONObject p=new JSONObject(v.detailContent(Collections.singletonList(key))).getJSONArray("list").getJSONObject(0);
                        check(p.getString("vod_id").equals(key),"detail mismatch");
                        String[] parts=p.getString("vod_play_url").split("#");
                        check(parts.length==(key.startsWith("bf_")?100:1),"episode count");
                        String link=parts[0].split("\\$")[1];
                        check(new JSONObject(v.playerContent(p.getString("vod_play_from"),link,null)).getInt("parse")==0,"stream");
                    }
                }
            }
            check(tested.size()==3,"missing preferred seasons");
        }
    }
}
