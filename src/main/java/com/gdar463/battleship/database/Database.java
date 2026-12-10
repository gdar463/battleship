package com.gdar463.battleship.database;

import java.nio.file.*;

/**
 * Rappresenta un pseudo-database, composto da file csv
 */
public class Database {
    /**
     * Singleton per garantire sempre l'accessibilità alla classe
     */
    public static Database INSTANCE = new Database();
    private final Path db;

    Database() {
        db = Paths.get(System.getProperty("catalina.base"), "database");
        try {
            Files.createDirectories(db);
        } catch (FileAlreadyExistsException ignored) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public Object get(BucketType bucket, String id) {
        Path file = getCsvPath(bucket, id);
        if (!Files.exists(file)) {
            return null;
        }
        String contents;
        Object obj;
        try {
            contents = Files.readString(file);
            obj = bucket.getClazz().getMethod("fromCsv", String.class, String.class)
                    .invoke(null, contents, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return obj;
    }

    public String createOrUpdate(BucketType bucket, DbObject object, String id) {
        Path file = getCsvPath(bucket, id);
        String out = object.toCsv();
        try {
            Files.writeString(file, out, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return id;
    }

    private Path getCsvPath(BucketType bucket, String id) {
        return db.resolve(bucket.getPrefix() + "." + id + ".csv");
    }
}
