import java.nio.file.*;
import java.sql.*;

/** Reprise explicite d'une base H2 de la PR D1 avant coordination des versions.
 * L'original est ouvert en lecture seule ; seule une NOUVELLE base est modifiée.
 * Exécution en mode fichier-source Java 21, avec le pilote H2 sur le classpath.
 */
public class ReprendreBaseD1 {
    public static void main(String[] args) throws Exception {
        if(args.length!=2) throw new IllegalArgumentException("Deux chemins H2 sans suffixe .mv.db : origine destination");
        Path origine=Path.of(args[0]).toAbsolutePath().normalize();
        Path destination=Path.of(args[1]).toAbsolutePath().normalize();
        if(origine.equals(destination) || Files.exists(Path.of(destination+".mv.db")))
            throw new IllegalArgumentException("La destination doit être une nouvelle base distincte.");
        if(origine.toString().contains(";") || destination.toString().contains(";"))throw new IllegalArgumentException("Chemin invalide");
        Path export=Files.createTempFile("mindcrime-reprise-d1-", ".sql");
        try {
            String table;
            try(Connection src=DriverManager.getConnection("jdbc:h2:file:"+origine+";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;IFEXISTS=TRUE;ACCESS_MODE_DATA=r","sa", "")) {
                table=historique(src);
                try(var s=src.createStatement();var r=s.executeQuery("SELECT \"description\",\"script\" FROM "+table+" WHERE \"version\"='2026120901'")) {
                    if(!r.next() || !r.getString(1).equals("d1 difficulte budget") || !r.getString(2).equals("V2026120901__d1_difficulte_budget.sql"))
                        throw new IllegalStateException("L'origine n'est pas la base D1 attendue ; aucune reprise effectuée.");
                }
                try(var s=src.createStatement()) {s.execute("SCRIPT TO '"+export.toString().replace("'","''")+"'");}
            }
            try(Connection dst=DriverManager.getConnection("jdbc:h2:file:"+destination+";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE","sa", "")) {
                try(var s=dst.createStatement()) {s.execute("RUNSCRIPT FROM '"+export.toString().replace("'","''")+"'");}
                table=historique(dst);
                try(var s=dst.createStatement()) {
                    int n=s.executeUpdate("UPDATE "+table+" SET \"version\"='2026120902',\"script\"='V2026120902__d1_difficulte_budget.sql' WHERE \"version\"='2026120901' AND \"description\"='d1 difficulte budget'");
                    if(n!=1)throw new IllegalStateException("La copie n'a pas l'historique attendu.");
                }
            }
            System.out.println("Copie D1 préparée : "+destination+". L'origine est conservée. Ouvrir la copie avec l'application intégrée pour appliquer les autres migrations.");
        } finally {Files.deleteIfExists(export);}
    }
    private static String historique(Connection c) throws SQLException {
        try(var r=c.getMetaData().getTables(null,null,null,new String[]{"TABLE","BASE TABLE"})) {
            while(r.next()) if(r.getString("TABLE_NAME").equals("flyway_schema_history"))
                return "\""+r.getString("TABLE_SCHEM")+"\".\"flyway_schema_history\"";
        }
        throw new IllegalStateException("Historique Flyway introuvable.");
    }
}
