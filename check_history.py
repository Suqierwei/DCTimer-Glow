"""Exercise production SQL on disposable SQLite data, not any user's database."""
from pathlib import Path
import re, sqlite3, subprocess, tempfile

pkg=Path(__file__).resolve().parent/'app/src/main/java/com/dctimer'
helper=(pkg/'database/DBHelper.java').read_text()
tables=re.findall(r'"(result\w+)"',helper.split('TBL_NAME = {')[1].split('};')[0])
assert len(tables)==16
with tempfile.TemporaryDirectory() as d:
    test=Path(d)/'Queries.java'
    test.write_text('''package com.dctimer.database;
class Queries {
 public static void main(String[] tables){
   for(int i=0;i<tables.length;i++)for(String s:SolveHistory.schema(tables[i],i))System.out.println(s);
   System.out.println(SolveHistory.query(tables));
 }
}''')
    subprocess.run(['javac','-d',d,str(pkg/'database/SolveHistory.java'),str(test)],check=True)
    *schema,stmt=subprocess.check_output(['java','-cp',d,'com.dctimer.database.Queries',*tables],text=True).splitlines()

for legacy in (False,True):
    db=sqlite3.connect(':memory:')
    db.execute('create table sessiontb(id integer,type integer)')
    db.executemany('insert into sessiontb values(?,?)',[(0,33),(1,32),(2,-25),(17,33),(18,32)])
    for i,t in enumerate(tables):
        fields='rest integer,resp integer,resd integer,scr text'
        if i==15 and legacy:fields='result integer,penalty integer,scramble text'
        db.execute('create table '+t+'(id integer,'+('sid integer,' if i==15 else '')+fields+',time text,note text,p1,p2,p3,p4,p5,p6,moves text,solve_meta text)')
    db.execute("insert into resulttb(id,rest,resp,resd,scr,time,note) values(1,10500,0,1,'abc','2026-01-01','saved')")
    db.execute("insert into result2(id,rest,resp,resd,time) values(1,1020,0,1,'2026-01-02')")
    db.execute("insert into result3(id,rest,resp,resd,time) values(1,2200,0,0,'2026-01-06')")
    if legacy:
        db.execute("insert into resultstb(id,sid,result,penalty,time) values(1,17,9200,1,'2026-01-04')")
        for sql in re.findall(r'db.execSQL\("(.*?)"\);',helper.split('if(legacy){')[1].split('installHistory(db);')[0]):db.execute(sql)
    else:db.execute("insert into resultstb(id,sid,rest,resp,resd,time) values(1,17,9200,1,1,'2026-01-04')")
    for sql in schema:db.execute(sql)
    assert db.execute('select scr,note,event_id from resulttb').fetchone()==('abc','saved',33)
    assert db.execute('select event_id from result3').fetchone()==(33,)
    def previous(event):
        rows=db.execute(stmt,(str(event),)).fetchall()
        if not rows:return None
        return rows[0][1],min(x for r in rows for x in r[2:] if x is not None)
    assert previous(0) is None
    assert previous(33)==(11200,10500) and previous(32)==(1020,1020)
    db.execute('update sessiontb set type=32 where id=0')
    db.execute("insert into resulttb(id,rest,resp,resd,time,event_id) values(2,1111,0,1,'2026-01-07',32)")
    assert previous(33)==(11200,10500) and previous(32)==(1111,1020)
    db.execute('update resultstb set resp=0 where sid=17')
    assert previous(33)==(9200,9200)
    db.execute('update resultstb set resd=0 where sid=17')
    assert previous(33)==(10500,10500)
    db.execute('delete from resulttb where id=1')
    assert previous(33) is None
    db.execute("insert into resultstb(id,sid,rest,resp,resd,time,event_id) values(2,17,18000,1,1,'2026-01-09',33)")
    assert previous(33)==(20000,20000)
    assert db.execute('pragma integrity_check').fetchone()==('ok',)
    db.close()
    print('PASS:', 'legacy' if legacy else 'v8', 'migration, 16 tables, events, +2, DNF, edits and deletion')
