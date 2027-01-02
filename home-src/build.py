"""Build the TVBox DEX. Uses Java 17, ECJ, Android's org.json and D8. No third-party classes are packaged."""
import os, pathlib, subprocess, json, sys, zipfile, hashlib
P=pathlib.Path
java=os.environ.get("TV_JAVA","java")
def run(*options):
    subprocess.run([java,*map(str,options)],check=True)
seed=P('seed.json').read_text(encoding='utf8').strip()
titles=json.loads(P('seasons.json').read_text(encoding='utf8'))
assert all('vod_play_url' not in row and row['provider'] in {'modu','bf'} for row in titles)
seasons=json.dumps(titles,ensure_ascii=False,separators=(',',':'))
year=max(int(f['vod_year']) for f in json.loads(seed))
assert len(seed.encode('utf8'))<60000
for d in ['build/classes','build/stubs','build/generated','build/test']:
    P(d).mkdir(parents=True,exist_ok=True)
P("build/generated/MovieSeed.java").write_text("package com.github.catvod.spider;\nfinal class MovieSeed { static final int YEAR="+str(year)+";\nstatic final String SEASONS="+json.dumps(seasons,ensure_ascii=False)+";\nstatic final String DATA="+json.dumps(seed,ensure_ascii=False)+";\n}\n",encoding="utf8")
def compile_to(path,cp,files):
    run("-jar","ecj.jar","-1.8","-encoding","UTF-8","-proc:none","-g:none","-classpath",os.pathsep.join(cp),"-d",path,*files)
compile_to("build/stubs",["android-json.jar"],list(P("stubs").rglob("*.java")))
cp=["build/stubs","android-json.jar"]
compile_to("build/classes",cp,["MyTVFilms.java","Init.java","build/generated/MovieSeed.java"])
if P('FilmTest.java').exists():
    compile_to("build/test",cp+["build/classes"],["FilmTest.java"])
    run("-cp",os.pathsep.join(cp+["build/test","build/classes"]),"com.github.catvod.spider.FilmTest")
run("-cp","d8.jar","com.android.tools.r8.D8","--release","--no-desugaring","--min-api","21","--classpath","build/stubs","--classpath","android-json.jar","--output","build/film.jar",*sorted(P("build/classes").rglob("*.class")))
with zipfile.ZipFile("build/film.jar") as z:
    payload=z.read("classes.dex")
    assert payload.startswith(b"dex\n") and b"Lcom/github/catvod/spider/MyTVFilms;" in payload
    assert z.namelist()==["classes.dex"]
print("jar",P('build/film.jar').stat().st_size,"sha256",hashlib.sha256(P("build/film.jar").read_bytes()).hexdigest())
