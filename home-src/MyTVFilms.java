package com.github.catvod.spider;

import com.github.catvod.crawler.Spider;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import java.net.*;
import java.util.regex.Pattern;

/** Curated cinema, fresh charts and user-initiated catalogue searches. */
public final class MyTVFilms extends Spider {
    private static final String API = "https://caiji.moduapi.cc/api.php/provide/vod/?ac=detail&";
    private static final int SIZE = 20;
    static final String[] THEMES = {"经典电影","爱国电影","人物传记","国学文化","动作电影","战争电影"};
    private static final Pattern UNSUITABLE = Pattern.compile(
        "峰回尸转|黄眼鬼|恐怖|惊悚|惊魂|恐惧|灵异|灵体|灵媒|通灵|招灵|招魂|还魂|亡魂|恶灵|凶灵|阴灵|冥界|幽灵|诡|邪祟|闹鬼|鬼|妖|尸|僵屍|丧屍|喪屍|屍|驱魔|恶魔|魔鬼|附身|咒|巫术|怪谈|凶宅|阴阳|血祭|血疫|吸血|蛊|超自然|生化|异兽|巨兽|怪物|怪兽|奇幻|玄幻|阴间|噩梦|祭灵|天师|捉妖|灵探|阴宅|怪力乱神|灵界|恶煞|降头|灵幻|zombie|ghost|horror|paranormal|supernatural|haunted|exorcis|vampire", Pattern.CASE_INSENSITIVE);
    private static final Pattern APPROVED = Pattern.compile("战争|历史|动作|传记|武侠|功夫|爱国|抗战|国学");
    private static final TimeZone ZONE = TimeZone.getTimeZone("Asia/Shanghai");
    private static final Pattern EXCLUDE = Pattern.compile(
        "漫剧|漫剧场|动态漫|动态漫画|动漫|动画|短剧|微剧|微短|速看|解说|预告|花絮|抢先|枪版|先导片|导视|连续剧|更新至|全集|第[0-9一二三四五六七八九十]+[季集]|未知|AI.{0,4}(漫|剧)|人工智能漫", Pattern.CASE_INSENSITIVE);
    private static final Set<String> TYPES = new HashSet<String>(Arrays.asList(
        "动作片","战争片","历史片","古装片","剧情片"));
    private volatile List<Film> cache;
    private volatile long expires;
    private volatile boolean updating;

    static class Film {
        final String id, name, pic, updated, genre, tags, section;
        final int year, hits, tid;
        Film(JSONObject x) {
            tid=x.optInt("type_id",0);
            tags=x.optString("vod_class",""); section=x.optString("section","");
            id=x.optString("vod_id",""); name=x.optString("vod_name","").trim();
            pic=x.optString("vod_pic",""); genre=x.optString("type_name","");
            updated=x.optString("vod_time",""); year=x.optInt("vod_year",0);
            hits=Math.max(0,x.optInt("vod_hits",0));
        }
        boolean valid(JSONObject x, int now) {
            String remarks=x.optString("vod_remarks","");
            String text=name+" / "+genre+" / "+remarks+" / "+tags+" / "+x.optString("vod_tag","")+" / "+x.optString("vod_sub","");
            String normalized=text.replaceAll("[\\s\\p{Z}\\p{Cf}·._/｜|【】\\-]","").replace('Ａ','A').replace('Ｉ','I');
            return tid>=10 && tid<=23 && TYPES.contains(genre) && section.isEmpty()
                && APPROVED.matcher(tags).find() && !UNSUITABLE.matcher(normalized).find()
                && !UNSUITABLE.matcher(x.optString("vod_content","")).find()
                && year>=now-1 && year<=now && id.matches("[0-9]+") && name.length()>0
                && pic.startsWith("https://") && !EXCLUDE.matcher(normalized).find()
                && !remarks.matches("(?i).*(TC|CAM|TS版).*")
                && x.optInt("vod_total",0)<=1 && "modum3u8".equals(x.optString("vod_play_from",""));
        }
        JSONObject card(boolean popular) throws Exception {
            String tag=(!section.isEmpty()?section:(popular?"人气":"新片"))+" · "+year;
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
    // Network results and the local charts cache are never used to populate the first screen.
    private static volatile List<Film> chosen;
    static synchronized List<Film> curated() throws Exception {
        if(chosen!=null) return chosen;
        JSONArray arr=new JSONArray(MovieSeed.DATA);
        List<Film> out=new ArrayList<Film>();
        Set<String> seen=new HashSet<String>();
        for(int i=0;i<arr.length();i++){
            JSONObject x=arr.getJSONObject(i);
            Film f=new Film(x);
            if(!Arrays.asList(THEMES).contains(f.section) || !f.pic.startsWith("https://")
                || !f.id.matches("[0-9]+") || !seen.add(f.id)
                || !"modum3u8".equals(x.optString("vod_play_from",""))
                || UNSUITABLE.matcher(f.name+f.tags+f.genre).find()
                || EXCLUDE.matcher(f.name+f.tags+f.genre).find()) continue;
            out.add(f);
        }
        chosen=Collections.unmodifiableList(out);
        return chosen;
    }
    static List<Film> theme(int n) throws Exception {
        List<Film> list=new ArrayList<Film>();
        for(Film f:curated()) if(THEMES[n].equals(f.section)) list.add(f);
        return list;
    }
    static JSONArray posters(int day) throws Exception {
        JSONArray cards=new JSONArray();
        List<List<Film>> shelves=new ArrayList<List<Film>>();
        for(int n=0;n<THEMES.length;n++) shelves.add(theme(n));
        // Start with one signature film from each theme and rotate the following rows daily.
        for(int row=0;row<curated().size() && cards.length()<SIZE;row++){
            for(List<Film> list:shelves){
                if(list.size()<=row || cards.length()==SIZE) continue;
                int index=row==0?0:1+(day+row-1)%(list.size()-1);
                cards.put(list.get(index).card(false));
            }
        }
        return cards;
    }
    static JSONArray posters() throws Exception {
        return posters(Calendar.getInstance(ZONE).get(Calendar.DAY_OF_YEAR));
    }
    static JSONObject get(String query) throws Exception {
        return request(API,query);
    }
    private static JSONObject request(String base,String query) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(base+query).openConnection();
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
        if(c!=null && c.getCacheDir()!=null) disk=new File(c.getCacheDir(),"mytv-movies-2.json");
    }
    private void loadCache(){
        if(disk==null || !disk.isFile() || disk.length()>1048576) return;
        try{
            byte[] data=new byte[(int)disk.length()];
            DataInputStream in=new DataInputStream(new FileInputStream(disk));
            try{in.readFully(data);}finally{in.close();}
            Map<String,Film> m=new LinkedHashMap<String,Film>();
            collect(m,new JSONArray(new String(data,"UTF-8")),year());
            if(m.isEmpty()) return;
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
                    .put("type_id",f.tid).put("vod_class",f.tags).put("vod_play_from","modum3u8").put("vod_remarks","正片"));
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
            String[] queries={"year="+current+"&pg=1","t=10","t=16","t=20","t=15","t=19","t=10&pg=2","t=16&pg=2"};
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
                if(!result.isEmpty()){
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
    static JSONObject home() throws Exception {
        JSONArray tabs=new JSONArray();
        for(int n=0;n<THEMES.length;n++) tabs.put(new JSONObject().put("type_id",String.valueOf(10+n)).put("type_name",THEMES[n]));
        tabs.put(new JSONObject().put("type_id","1").put("type_name","年度最新电影"));
        tabs.put(new JSONObject().put("type_id","2").put("type_name","人气影片"));
        return new JSONObject().put("class",tabs).put("list",posters());
    }
    public String homeContent(boolean filter) throws Exception { films(); return home().toString(); }
    public String homeVideoContent() throws Exception {
        return new JSONObject().put("list",posters()).toString();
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
        for(int n=0;n<THEMES.length;n++){
            if(String.valueOf(n+10).equals(tid)) return page(theme(n),false,pageNumber(pg)).toString();
        }
        return page(films(),"2".equals(tid),pageNumber(pg)).toString();
    }
    // The regular search remains at Modu. Only an explicit title search fans out.
    private static final String BF="https://app.bfzyapi.com/api.php/provide/vod/?ac=detail&";
    static String queryText(String raw) {
        String q=raw.trim().replace("持戒入宋","持械入宋");
        String compact=q.replaceAll("[\\s\\p{Z}《》]","").replace("持戒入宋","持械入宋");
        return compact.startsWith("持械入宋")?compact:q;
    }
    static String season(String title) {
        return title.replaceAll("[\\s\\p{Z}：:·《》]","").replace("AI短剧","");
    }
    private static JSONArray searchAt(String base,String q,int pg) throws Exception {
        JSONObject data=request(base,"wd="+URLEncoder.encode(q,"UTF-8")+"&pg="+pg);
        JSONArray list=data.optJSONArray("list");
        return list==null?new JSONArray():list;
    }
    private static int seasonNumber(JSONObject item) {
        String text=item.optString("vod_name","");
        String[] numbers={"一","二","三","四","五","六","七","八","九","十","十一","十二"};
        for(int i=0;i<numbers.length;i++) if(text.contains("第"+numbers[i]+"季")) return i+1;
        return 99;
    }
    static JSONArray matchSong(String raw,JSONArray primary,JSONArray backup) throws Exception {
        String keyword=season(queryText(raw));
        List<JSONObject> checked=new ArrayList<JSONObject>();
        LinkedHashMap<String,JSONObject> others=new LinkedHashMap<String,JSONObject>();
        Set<String> titles=new HashSet<String>();
        for(int provider=0;provider<2;provider++){
            JSONArray rows=provider==0?primary:backup;
            for(int i=0;i<rows.length();i++){
                JSONObject x=rows.optJSONObject(i);
                if(x==null) continue;
                String title=x.optString("vod_name","");
                String clean=season(title);
                if(clean.equals("持械入宋")) clean+="第一季";
                if(!clean.startsWith("持械入宋") || !clean.contains(keyword)) continue;
                String id=x.optString("vod_id","");
                String links=x.optString("vod_play_url","");
                if(!id.matches("[0-9]{1,12}") || (!links.contains(".m3u8") && !x.optBoolean("offline",false))) continue;
                boolean local=x.optBoolean("offline",false);
                int episodes=local?x.optInt("episodes",1):links.split("#").length;
                boolean split=episodes>1;
                boolean preferred=(provider==0 && (id.equals("92854") || id.equals("94567")))
                    || (provider==1 && id.equals("175399") && split);
                String alias=raw.contains("持戒")?"（"+raw+"）":"";
                String tag=(provider==0?"魔都":"暴风")+(split?" · "+episodes+"集":" · 合集")+(local?" · 缓存目录":"");
                JSONObject item=new JSONObject().put("vod_id",provider==0?id:"bf_"+id)
                    .put("vod_name",clean+alias).put("vod_pic",x.optString("vod_pic",""))
                    .put("vod_year",x.optString("vod_year","")).put("type_name",x.optString("type_name",""))
                    .put("vod_remarks",preferred?tag:tag+(links.contains("://s3.bfllvip.com/")?" · 连接异常":" · 待验证"));
                if(preferred && titles.add(clean)) {
                    if(split) checked.add(0,item); else checked.add(item);
                }else if(!others.containsKey(clean) || split) others.put(clean,item);
            }
        }
        JSONArray results=new JSONArray();
        List<JSONObject> later=new ArrayList<JSONObject>();
        for(Map.Entry<String,JSONObject> e:others.entrySet()) if(!titles.contains(e.getKey())) later.add(e.getValue());
        Comparator<JSONObject> order=new Comparator<JSONObject>() {
            public int compare(JSONObject a,JSONObject b) {
                return seasonNumber(a)-seasonNumber(b);
            }
        };
        Collections.sort(checked,order);
        Collections.sort(later,order);
        for(JSONObject row:checked) results.put(row);
        for(JSONObject row:later) results.put(row);
        return results;
    }
    // Only known catalogue IDs and poster metadata are stored. Playback is always looked up live.
    static void fillMissing(JSONArray[] parts) throws Exception {
        JSONArray known=new JSONArray(MovieSeed.SEASONS);
        for(int i=0;i<known.length();i++){
            JSONObject record=known.getJSONObject(i);
            JSONArray rows=parts["bf".equals(record.getString("provider"))?1:0];
            boolean found=false;
            for(int j=0;j<rows.length();j++){
                JSONObject row=rows.optJSONObject(j);
                if(row!=null && record.getString("vod_id").equals(row.optString("vod_id",""))){found=true;break;}
            }
            if(!found) rows.put(record.put("offline",true));
        }
    }
    private static JSONArray songSearch(final String raw,final int pg) throws Exception {
        ExecutorService worker=Executors.newFixedThreadPool(2);
        try{
            List<Callable<JSONArray>> tasks=new ArrayList<Callable<JSONArray>>();
            for(final String base:new String[]{API,BF}){
                tasks.add(new Callable<JSONArray>(){
                    public JSONArray call() throws Exception {return searchAt(base,"持械入宋",pg);}
                });
            }
            List<Future<JSONArray>> done=worker.invokeAll(tasks,7,TimeUnit.SECONDS);
            JSONArray[] parts={new JSONArray(),new JSONArray()};
            for(int n=0;n<done.size();n++) try{parts[n]=done.get(n).get();}catch(Exception ignored){}
            fillMissing(parts);
            return matchSong(raw,parts[0],parts[1]);
        }finally{worker.shutdownNow();}
    }
    public String detailContent(List<String> ids) throws Exception {
        if(ids==null || ids.isEmpty() || ids.get(0)==null || !ids.get(0).matches("(bf_)?[0-9]{1,12}")) return "{\"list\":[]}";
        String key=ids.get(0);
        boolean bf=key.startsWith("bf_");
        String id=bf?key.substring(3):key;
        JSONObject data;
        try { data=request(bf?BF:API,"ids="+id); }
        catch(IOException failed){
            if(!bf) throw failed;
            data=request("https://bfzyapi.com/api.php/provide/vod/?ac=detail&","ids="+id);
        }
        JSONArray list=data.optJSONArray("list");
        if(list==null || list.length()!=1 || !id.equals(list.getJSONObject(0).optString("vod_id","")))
            return "{\"list\":[]}";
        if(bf){
            JSONObject row=list.getJSONObject(0);
            if(!season(row.optString("vod_name","")).startsWith("持械入宋")) return "{\"list\":[]}";
            row.put("vod_id",key);
        }
        return data.toString();
    }
    public String searchContent(String q,boolean quick) throws Exception {return searchContent(q,quick,"1");}
    public String searchContent(String q,boolean quick,String pg) throws Exception {
        if(q==null || q.trim().isEmpty()) return "{\"list\":[]}";
        String input=q.trim();
        String query=queryText(input);
        if(season(query).startsWith("持械入宋")){
            int p=pageNumber(pg);
            JSONArray rows=p==1?songSearch(input,p):new JSONArray();
            return new JSONObject().put("list",rows).put("page",p).put("pagecount",1)
                .put("total",rows.length()).put("limit",20).toString();
        }
        return get("wd="+URLEncoder.encode(query,"UTF-8")+"&pg="+pageNumber(pg)).toString();
    }
    public String playerContent(String flag,String id,List<String> flags) throws Exception {
        if(id==null || !id.startsWith("https://")) return "{}";
        URL u=new URL(id);
        if(!u.getPath().endsWith(".m3u8") || u.getUserInfo()!=null) return "{}";
        return new JSONObject().put("parse",0).put("playUrl","").put("url",id).put("flag",flag).toString();
    }
}
