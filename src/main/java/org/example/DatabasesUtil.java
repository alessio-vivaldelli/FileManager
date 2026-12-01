package org.example;

import javax.swing.filechooser.FileSystemView;
import java.awt.*;
import java.io.File;
import java.sql.ResultSet;
import java.util.*;
import java.util.List;

public final class DatabasesUtil {

    private static final int MIN_COLOR_COMPONENT = 64;
    private static final int COLOR_COMPONENT_RANGE = 190;

    private static List<File> shortcutFiles;
    private static List<File> favouriteFiles;
    private static Map<String, List<Integer>> filesTagMap;
    private static Map<Integer, List<String>> tagIdPathMap;
    private static Map<String, Integer> tagsMap;
    private static Map<String, String> tagsColorMap;
    private static int maxTagId = 0;


    public static void initDatabaseData(){
        SQLiteManage sql = new SQLiteManage();
        shortcutFiles = new ArrayList<>();


        if(!(sql.checkTableExist(SQLiteManage.TAG_INFO_TABLE))){
            sql.createNewTable(SQLiteManage.TAG_INFO_TABLE);
        }
        if(!(sql.checkTableExist(SQLiteManage.TAG_TABLE))){
            sql.createNewTable(SQLiteManage.TAG_TABLE);
        }
        if(!(sql.checkTableExist(SQLiteManage.FAVOURITES_TABLE))){
            sql.createNewTable(SQLiteManage.FAVOURITES_TABLE);
        }

        loadTagInfoData(sql.getTableContent(SQLiteManage.TAG_INFO_TABLE));
        loadTagsData(sql.getTableContent(SQLiteManage.TAG_TABLE));
        loadFavouritesData(sql.getTableContent(SQLiteManage.FAVOURITES_TABLE));

        if(shortcutFiles.isEmpty()){
            initShortcuts(sql);
        }

        sql.closeConnection();
    }

    private static void loadTagInfoData(ResultSet resultSet){
        tagsMap = new HashMap<>();
        tagsColorMap = new HashMap<>();
        try {
            while (resultSet.next()){
                int id = resultSet.getInt("id");
                String tagName = resultSet.getString("TagName");
                String tagColor = resultSet.getString("TagColor");
                int taggedElements = resultSet.getInt("TaggedElements");
                maxTagId = id;
                tagsMap.put(tagName, id);
                tagsColorMap.put(tagName, tagColor);
            }
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }

    private static void loadTagsData(ResultSet resultSet) {
        filesTagMap = new HashMap<>();
        tagIdPathMap = new HashMap<>();
        List<String> toDelete = new ArrayList<>();

        try {
            while (resultSet.next()) {
                int tagId = resultSet.getInt("TagID");
                String filePath = resultSet.getString("FilePath");

                if (!(new File(filePath)).exists()) {
                    toDelete.add(filePath);
                    continue;
                }

                addTagAssociation(filePath, tagId);
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        for (String s : toDelete) {
            removeFileFromTables(s);
        }
    }
    private static void loadFavouritesData(ResultSet resultSet){

        shortcutFiles = new ArrayList<>();
        File file = new File("Favourite"){
            @Override
            public String getName() {
                return "Favourite";
            }
        };
        shortcutFiles.add(file);
        favouriteFiles = new ArrayList<>();
        List<String> toDelete = new ArrayList<>();

        try {
            while (resultSet.next()){
//                int id = resultSet.getInt("id");
                boolean isShortcut = resultSet.getBoolean("isShortcut");
//                String DisplayName = resultSet.getString("DisplayName");
                String folderPath = resultSet.getString("FolderPath");
                if(!(new File(folderPath)).exists()){
                    toDelete.add(folderPath);
                    continue;
                }
                if(isShortcut){
                    shortcutFiles.add(new File(folderPath));
                }else {
                    favouriteFiles.add(new File(folderPath));
                }
            }
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        for(String s : toDelete){
            removeFileFromTables(s);
        }
    }

    private static void initShortcuts(SQLiteManage sql){

        List<File> defaultDir = new ArrayList<>();
        FileSystemView fsv = FileSystemView.getFileSystemView();

        File desktop = fsv.getHomeDirectory();
        if(desktop.exists()){defaultDir.add(desktop);}
        File documents = fsv.getDefaultDirectory();
        if(documents.exists()){defaultDir.add(documents);}
        File downloads = new File(System.getProperty("user.home") + "/Downloads");
        if(downloads.exists()){defaultDir.add(downloads);}
        File pictures = new File(System.getProperty("user.home") + "/Pictures");
        if(pictures.exists()){defaultDir.add(pictures);}

        defaultDir.forEach(file -> {
            sql.insertRowIntoFavourites(true, file.getName(), file.getPath());
        });

    }

    public static List<String> getSubsTags(File file){
        List<Integer> tagIds = filesTagMap.get(file.getPath());
        List<String> tagNames = new ArrayList<>();
        if(tagIds == null){return tagNames;}
        tagIds.forEach( (id) -> {
            tagNames.add(getTagStringFromID(id));
        });

        return tagNames;
    }

    public static boolean isFileFavourite(File file){return favouriteFiles.contains(file);}

    public static void addShortcut(String displayName, String filePath){
        SQLiteManage sql = new SQLiteManage();
        shortcutFiles.add(new File(filePath));
        sql.insertRowIntoFavourites(true, "", filePath);
        sql.closeConnection();
    }

    private static void removeFileFromTables(String filePath){
        SQLiteManage sql = new SQLiteManage();
        sql.removeFile(filePath);
        sql.closeConnection();
    }

    public static void removeShortcut(String displayName, String filePath){
        SQLiteManage sql = new SQLiteManage();
        sql.removeFromFavouriteTable(filePath, true);
        sql.closeConnection();
    }

    public static void removeFavourite(String filePath){
        SQLiteManage sql = new SQLiteManage();
        sql.removeFromFavouriteTable(filePath, false);
        favouriteFiles.remove(new File(filePath));
        sql.closeConnection();
    }

    public static void removeTagFromFile(String filePath, String tag){
        SQLiteManage sql = new SQLiteManage();
        sql.removeTagFromFile(filePath, getTagIdFromString(tag));

        List<Integer> fileTagIds = filesTagMap.get(filePath);
        fileTagIds.remove(fileTagIds.indexOf(getTagIdFromString(tag)));
        if(fileTagIds.isEmpty()){filesTagMap.remove(filePath);}
        else {filesTagMap.put(filePath, fileTagIds);}

        List<String> tagFilePaths = tagIdPathMap.get(getTagIdFromString(tag));
        tagFilePaths.remove(filePath);
        if(tagFilePaths.isEmpty()){tagIdPathMap.remove(getTagIdFromString(tag));}
        else {tagIdPathMap.put(getTagIdFromString(tag), tagFilePaths);}

        sql.closeConnection();
    }

    public static void addFavourite(String displayName, String filePath){
        SQLiteManage sql = new SQLiteManage();
        favouriteFiles.add(new File(filePath));
        sql.insertRowIntoFavourites(false, "", filePath);
        sql.closeConnection();
    }

    public static void  newTag(String tagName){
        SQLiteManage sql = new SQLiteManage();
        maxTagId++;
        String tagColor = generateNewColor();
        sql.insertRowIntoTagInfo(tagName, tagColor, -1);
        tagsMap.put(tagName, maxTagId);
        tagsColorMap.put(tagName, tagColor);
        sql.closeConnection();
    }

    public static void  newTag(String tagName, String tagColor){
        SQLiteManage sql = new SQLiteManage();
        maxTagId++;
        sql.insertRowIntoTagInfo(tagName, tagColor, -1);
        tagsMap.put(tagName, maxTagId);
        tagsColorMap.put(tagName, tagColor);
        sql.closeConnection();
    }

    public static void deleteTag(String tagName){
        SQLiteManage sql = new SQLiteManage();
        sql.deleteTag(tagName);

        loadTagInfoData(sql.getTableContent(SQLiteManage.TAG_INFO_TABLE));
        loadTagsData(sql.getTableContent(SQLiteManage.TAG_TABLE));

        sql.closeConnection();
    }

    public static void newFileTag(String tagName, String filePath) {
        SQLiteManage sql = new SQLiteManage();

        int tagId = getTagIdFromString(tagName);

        sql.insertRowIntoTag(tagId, filePath);

        addTagAssociation(filePath, tagId);

        sql.closeConnection();
    }

    public static String getTagStringFromID(int tagId){
        String tagName = null;
        for (Map.Entry<String, Integer> entry : tagsMap.entrySet()) {
            if (entry.getValue() == tagId) {
                tagName = entry.getKey();
                break;
            }
        }
        return tagName;
    }

    public static int getTagIdFromString(String tag){return tagsMap.get(tag);}

    public static boolean tagExist(String tagName){return tagsMap.containsKey(tagName);}

    public static String getColorFromTag(String tag){return tagsColorMap.get(tag);}

    public static List<File> getShortcutData(){return shortcutFiles;}

    public static List<File> getFavouritesData(){return favouriteFiles;}

    private static boolean colorExist(String color) {
        for(Map.Entry<String, String> val : tagsColorMap.entrySet()){
            if(val.getValue().equals(color)){return true;}
        }return false;
    }

    public static String generateNewColor(){
        Random random = new Random();

        int red = MIN_COLOR_COMPONENT + random.nextInt(COLOR_COMPONENT_RANGE);
        int green = MIN_COLOR_COMPONENT + random.nextInt(COLOR_COMPONENT_RANGE);
        int blue = MIN_COLOR_COMPONENT + random.nextInt(COLOR_COMPONENT_RANGE);

        Color pastelColor = new Color(red, green, blue);

        while ((colorExist(colorToHEX(pastelColor)))){
            red = MIN_COLOR_COMPONENT + random.nextInt(COLOR_COMPONENT_RANGE);
            green = MIN_COLOR_COMPONENT + random.nextInt(COLOR_COMPONENT_RANGE);
            blue = MIN_COLOR_COMPONENT + random.nextInt(COLOR_COMPONENT_RANGE);
            pastelColor = new Color(red, green, blue);
        }

        return colorToHEX(pastelColor);
    }

    public static String colorToHEX(Color color){
        int red = color.getRed();
        int green = color.getGreen();
        int blue = color.getBlue();
        return String.format("#%02X%02X%02X", red, green, blue);
    }

    public static Map<String, List<Integer>> getFilesTagMap(){return filesTagMap;}

    public static Map<String, Integer> getTagsMap(){return tagsMap;}

    public static Map<String, String> getTagsColorMap() {return tagsColorMap;}

    public static List<File> getFilesFromTags(List<String> selectedTags){
        Set<File> matchingFiles = new HashSet<>();
        selectedTags.forEach((tag) -> {
            List<String> list = tagIdPathMap.get(getTagIdFromString(tag));
            if(list != null) {
                for (String path : list) {
                    File f = new File(path);
                    matchingFiles.add(f);
                }
            }
        });

        return matchingFiles.stream().toList();
    }
    private static void addTagAssociation(String filePath, int tagId) {
        filesTagMap.computeIfAbsent(filePath, key -> new ArrayList<>())
                .add(tagId);

        tagIdPathMap.computeIfAbsent(tagId, key -> new ArrayList<>())
                .add(filePath);
    }
}
