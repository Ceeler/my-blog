package space.tild.storage;

public interface FileStorage {

    byte[] getFile(String fileName);

    void storeFile(String fileName, byte[] data);

    void deleteFile(String fileName);


}
