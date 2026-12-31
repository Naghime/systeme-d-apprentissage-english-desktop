import json
data="\n\n".join(open(f,encoding="utf-8").read().strip() for f in ["a0.txt","a1.txt","a2.txt","b.txt"])
html=open("app.html",encoding="utf-8").read().replace("__DATA__",json.dumps(data,ensure_ascii=False).replace("</","<\\/"))
open("English-Darija.html","w",encoding="utf-8").write(html)
