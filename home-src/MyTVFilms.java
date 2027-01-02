package com.github.catvod.spider;

import com.github.catvod.crawler.Spider;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import java.net.*;
import java.util.regex.Pattern;

/** TVBox movie recommendations. All requests go to the existing Modu catalogue. */
public final class MyTVFilms extends Spider {
    private static final String API = "https://caiji.moduapi.cc/api.php/provide/vod/?ac=detail&";
    private static final int SIZE = 20;
    private static final TimeZone ZONE = TimeZone.getTimeZone("Asia/Shanghai");
    private static final Pattern EXCLUDE = Pattern.compile(
        "漫剧|漫剧场|动态漫|动态漫画|动漫|动画|短剧|微剧|微短|速看|解说|预告|花絮|抢先|枪版|先导片|导视|连续剧|更新至|全集|第[0-9一二三四五六七八九十]+[季集]|未知|AI.{0,4}(漫|剧)|人工智能漫", Pattern.CASE_INSENSITIVE);
    private static final Set<String> TYPES = new HashSet<String>(Arrays.asList(
        "动作片","喜剧片","爱情片","科幻片","恐怖片","剧情片","战争片","惊悚片","家庭片","古装片","历史片","悬疑片","犯罪片","灾难片"));
    private volatile List<Film> cache;
    private volatile long expires;
    private volatile boolean updating;

    static class Film {
        final String id, name, pic, updated, genre;
        final int year, hits, tid;
        Film(JSONObject x) {
            tid=x.optInt("type_id",0);
            id=x.optString("vod_id",""); name=x.optString("vod_name","").trim();
            pic=x.optString("vod_pic",""); genre=x.optString("type_name","");
            updated=x.optString("vod_time",""); year=x.optInt("vod_year",0);
            hits=Math.max(0,x.optInt("vod_hits",0));
        }
        boolean valid(JSONObject x, int now) {
            String remarks=x.optString("vod_remarks","");
            String text=name+remarks+x.optString("vod_class","")+x.optString("vod_tag","");
            String normalized=text.replaceAll("[\\s\\p{Z}\\p{Cf}·._/｜|【】\\-]","").replace('Ａ','A').replace('Ｉ','I');
            return tid>=10 && tid<=23 && TYPES.contains(genre)
                && year>=now-1 && year<=now && id.matches("[0-9]+") && name.length()>0
                && pic.startsWith("https://") && !EXCLUDE.matcher(normalized).find()
                && !remarks.matches("(?i).*(TC|CAM|TS版).*")
                && x.optInt("vod_total",0)<=1 && "modum3u8".equals(x.optString("vod_play_from",""));
        }
        JSONObject card(boolean popular) throws Exception {
            String tag=popular ? "人气 · "+year : "新片 · "+year;
            return new JSONObject().put("vod_id",id).put("vod_name",name).put("vod_pic",pic)
                .put("vod_year",String.valueOf(year)).put("type_name",genre).put("vod_remarks",tag);
        }
    }

    static int year() { return Calendar.getInstance(ZONE).get(Calendar.YEAR); }
    static void collect(Map<String,Film> out, JSONArray list, int current) {
        if (list==null) return;
        for(int i=0;i<list.length();i++){
            JSONObject x=list.optJSONObject(i);
            if(x==null) continue;
            Film f=new Film(x);
            if(f.valid(x,current)) out.put(f.id,f);
        }
    }
    private static List<Film> ordered(Collection<Film> input, final boolean hot) {
        List<Film> films=new ArrayList<Film>(input);
        Collections.sort(films,new Comparator<Film>(){
            public int compare(Film a,Film b){
                if(hot && b.hits!=a.hits) return b.hits>a.hits?1:-1;
                if(b.year!=a.year) return b.year-a.year;
                int v=b.updated.compareTo(a.updated);
                return v!=0?v:b.id.compareTo(a.id);
            }
        });
        Set<String> seen=new HashSet<String>();
        Iterator<Film> it=films.iterator();
        while(it.hasNext()){
            Film f=it.next();
            if(!seen.add(f.name.replaceAll("[\\s\\p{Z}\\p{Cf}]","")+"@"+f.year)) it.remove();
        }
        return films;
    }
    static JSONArray posters(List<Film> films) throws Exception {
        JSONArray cards=new JSONArray();
        Set<String> used=new HashSet<String>();
        for(int pass=0;pass<2;pass++){
            boolean hot=pass==1;
            for(Film f:ordered(films,hot)){
                if(cards.length()>=(pass==0?SIZE/2:SIZE)) break;
                if(used.add(f.name.replaceAll("[\\s\\p{Z}\\p{Cf}]","")+"@"+f.year)) cards.put(f.card(hot));
            }
        }
        return cards;
    }
    static JSONObject get(String query) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(API+query).openConnection();
        c.setInstanceFollowRedirects(false);
        c.setConnectTimeout(5500); c.setReadTimeout(7500);
        c.setRequestProperty("User-Agent","okhttp/4.12.0");
        c.setRequestProperty("Accept","application/json");
        try{
            if(c.getResponseCode()!=200) throw new IOException("Catalogue returned "+c.getResponseCode());
            InputStream in=c.getInputStream();
            try{
                ByteArrayOutputStream b=new ByteArrayOutputStream();
                byte[] bytes=new byte[8192]; int n;
                while((n=in.read(bytes))!=-1){
                    if(b.size()+n>2097152) throw new IOException("Catalogue response too large");
                    b.write(bytes,0,n);
                }
                return new JSONObject(b.toString("UTF-8"));
            }finally{in.close();}
        }finally{c.disconnect();}
    }
    private static List<Film> initial() throws Exception {
        Map<String,Film> map=new LinkedHashMap<String,Film>();
        collect(map,new JSONArray(MovieSeed.DATA),MovieSeed.YEAR);
        return new ArrayList<Film>(map.values());
    }

    private File disk;
    public void init(android.content.Context c) { init(c,""); }
    public void init(android.content.Context c,String ext) {
        if(c!=null && c.getCacheDir()!=null) disk=new File(c.getCacheDir(),"mytv-movies-1.json");
    }
    private void loadCache(){
        if(disk==null || !disk.isFile() || disk.length()>1048576) return;
        try{
            byte[] data=new byte[(int)disk.length()];
            DataInputStream in=new DataInputStream(new FileInputStream(disk));
            try{in.readFully(data);}finally{in.close();}
            Map<String,Film> m=new LinkedHashMap<String,Film>();
            collect(m,new JSONArray(new String(data,"UTF-8")),year());
            if(m.size()<SIZE) return;
            cache=new ArrayList<Film>(m.values());
            expires=Math.min(disk.lastModified(),System.currentTimeMillis())+3*3600000L;
        }catch(Exception ignored){}
    }
    private void saveCache(List<Film> movies) {
        if(disk==null) return;
        try{
            JSONArray list=new JSONArray();
            for(Film f:movies){
                list.put(f.card(false).put("vod_hits",f.hits).put("vod_time",f.updated)
                    .put("type_id",f.tid).put("vod_play_from","modum3u8").put("vod_remarks","正片"));
            }
            File temp=new File(disk.getPath()+".tmp");
            FileOutputStream out=new FileOutputStream(temp);
            try{out.write(list.toString().getBytes("UTF-8"));}finally{out.close();}
            if(!temp.renameTo(disk)) temp.delete();
        }catch(Exception ignored){}
    }
    private void refresh(){
        final int current=year();
        final Map<String,Film> fresh=new LinkedHashMap<String,Film>();
        final ExecutorService pool=Executors.newFixedThreadPool(3);
        try{
            List<Callable<JSONArray>> jobs=new ArrayList<Callable<JSONArray>>();
            String[] queries={"year="+current+"&pg=1","t=10","t=15","t=11","t=13","t=12","t=21","t=22","t=14","t=17","t=16","t=18","t=19","t=20","t=23"};
            for(final String query:queries) {
                jobs.add(new Callable<JSONArray>() {
                    public JSONArray call() throws Exception {return get(query).optJSONArray("list");}
                });
            }
            List<Future<JSONArray>> done=pool.invokeAll(jobs,40,TimeUnit.SECONDS);
            for(Future<JSONArray> future:done) {
                try{collect(fresh,future.get(),current);}catch(Exception ignored){}
            }
            if(!fresh.isEmpty()){
                Map<String,Film> merged=new LinkedHashMap<String,Film>();
                for(Film old:cache) if(old.year>=current-1 && old.year<=current) merged.put(old.id,old);
                merged.putAll(fresh);
                List<Film> latest=ordered(merged.values(),false);
                List<Film> hot=ordered(merged.values(),true);
                merged.clear();
                for(int i=0;i<Math.min(latest.size(),140);i++) merged.put(latest.get(i).id,latest.get(i));
                for(int i=0;i<Math.min(hot.size(),80);i++) merged.put(hot.get(i).id,hot.get(i));
                List<Film> result=new ArrayList<Film>(merged.values());
                if(result.size()>=SIZE){
                    cache=result;
                    saveCache(result);
                    expires=System.currentTimeMillis()+3*3600000L;
                }
            }
        }catch(Exception ignored){}finally{pool.shutdownNow();updating=false;}
    }
    private synchronized List<Film> films() throws Exception {
        if(cache==null) loadCache();
        if(cache==null) cache=initial();
        if(!updating && System.currentTimeMillis()>=expires){
            updating=true;
            expires=System.currentTimeMillis()+300000L;
            Thread worker=new Thread(new Runnable(){ public void run(){refresh();} },"MyTV films");
            worker.setDaemon(true); worker.start();
        }
        return cache;
    }
    static JSONObject home(List<Film> shelf) throws Exception {
        JSONArray tabs=new JSONArray();
        tabs.put(new JSONObject().put("type_id","1").put("type_name","年度最新电影"));
        tabs.put(new JSONObject().put("type_id","2").put("type_name","人气影片"));
        return new JSONObject().put("class",tabs).put("list",posters(shelf));
    }
    public String homeContent(boolean filter) throws Exception { return home(films()).toString(); }
    public String homeVideoContent() throws Exception {
        return new JSONObject().put("list",posters(films())).toString();
    }
    private static int pageNumber(String text){
        try{return Math.max(1,Math.min(10000,Integer.parseInt(text)));}catch(Exception ignored){return 1;}
    }
    static JSONObject page(List<Film> shelf,boolean hot,int p) throws Exception {
        List<Film> movies=ordered(shelf,hot);
        JSONArray list=new JSONArray();
        for(int i=(p-1)*SIZE;i<Math.min(movies.size(),p*SIZE);i++) list.put(movies.get(i).card(hot));
        return new JSONObject().put("list",list).put("page",p).put("total",movies.size())
            .put("pagecount",(movies.size()+SIZE-1)/SIZE).put("limit",SIZE);
    }
    public String categoryContent(String tid,String pg,boolean filter,HashMap<String,String> ext) throws Exception {
        return page(films(),"2".equals(tid),pageNumber(pg)).toString();
    }
    public String detailContent(List<String> ids) throws Exception {
        if(ids==null || ids.isEmpty() || !ids.get(0).matches("[0-9]{1,12}")) return "{\"list\":[]}";
        JSONObject data=get("ids="+ids.get(0));
        JSONArray list=data.optJSONArray("list");
        if(list==null || list.length()!=1 || !ids.get(0).equals(list.getJSONObject(0).optString("vod_id","")))
            return "{\"list\":[]}";
        return data.toString();
    }
    public String searchContent(String q,boolean quick) throws Exception {return searchContent(q,quick,"1");}
    public String searchContent(String q,boolean quick,String pg) throws Exception {
        if(q==null || q.trim().length()==0) return "{\"list\":[]}";
        return get("wd="+URLEncoder.encode(q.trim(),"UTF-8")+"&pg="+pageNumber(pg)).toString();
    }
    public String playerContent(String flag,String id,List<String> flags) throws Exception {
        if(id==null || !id.startsWith("https://")) return "{}";
        URL u=new URL(id);
        if(!u.getPath().endsWith(".m3u8") || u.getUserInfo()!=null) return "{}";
        return new JSONObject().put("parse",0).put("playUrl","").put("url",id).put("flag",flag).toString();
    }
}
