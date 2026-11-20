import pymysql,time,sys
c=pymysql.connect(host="rm-bp157202j79wzs682to.mysql.rds.aliyuncs.com",port=3306,user="root",password="MKZGCU8mib63jeTU",charset="utf8mb4",connect_timeout=10,read_timeout=30)
cur=c.cursor(); start=time.time(); seen=set()
while time.time()-start<120:
    cur.execute("select INFO,TIME from information_schema.processlist where COMMAND<>'Sleep' and INFO like '%finance_user_cash%'")
    for info,t in cur.fetchall():
        key=info[:400]
        if key in seen: continue
        seen.add(key)
        print("=== t=",t)
        print(info)
        print()
    time.sleep(3)

