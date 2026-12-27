package com.dctimer.database;

/** SQL for the 15 legacy single-session tables and the shared table. */
final class SolveHistory {
    private SolveHistory() {}

    static String[] schema(String table,int index) {
        String sid=index==15?table+".sid":Integer.toString(index);
        // Freeze the only event metadata available on pre-v9 solves before a session changes.
        return new String[]{
            "ALTER TABLE "+table+" ADD COLUMN event_id INTEGER",
            "UPDATE "+table+" SET event_id=(SELECT CASE WHEN type=-25 THEN 33 ELSE type END FROM sessiontb WHERE id="+sid+" LIMIT 1)",
            "CREATE INDEX "+table+"_best ON "+table+"(event_id,resd,resp,rest)",
            "CREATE INDEX "+table+"_latest ON "+table+"(event_id,resd,time)"
        };
    }

    // Each table supplies at most one row. Separate minimums let SQLite seek to
    // the first non-penalized and +2 entries instead of sorting all solves.
    static String query(String[] tables) {
        StringBuilder sql=new StringBuilder();
        for(String t:tables){
            if(sql.length()!=0)sql.append(" UNION ALL ");
            String valid=" FROM "+t+" WHERE event_id=?1 AND resd=1 AND rest>0";
            sql.append("SELECT * FROM (SELECT time AS stamp,rest+resp*2000 AS elapsed,")
                .append("(SELECT min(rest)").append(valid).append(" AND resp=0),")
                .append("(SELECT min(rest)+2000").append(valid).append(" AND resp=1)")
                .append(valid).append(" AND resp IN (0,1) ORDER BY time DESC,rowid DESC LIMIT 1)");
        }
        return sql.append(" ORDER BY stamp DESC").toString();
    }
}
