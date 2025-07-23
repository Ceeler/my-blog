package space.tild.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import space.tild.exception.NotFoundException;
import space.tild.exception.StorageException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FilePathStorage implements FileStorage {

    private final Path rootDir;

    public FilePathStorage(@Value("${storage.rootDir:images}") String rootDir) {
        this.rootDir = Paths.get(rootDir);
        try {
            Files.createDirectories(this.rootDir);
        } catch (Exception e) {
            throw new RuntimeException("Cannot init storage directory: " + rootDir);
        }
    }

    @Override
    public byte[] getFile(String fileName) {
        try {
            return Files.readAllBytes(rootDir.resolve(fileName));
        } catch (Exception e) {
            throw new NotFoundException("Cannot read file: " + fileName);
        }
    }

    @Override
    public void storeFile(String fileName, byte[] data) {
        try {
            Files.write(rootDir.resolve(fileName), data);
        } catch (Exception e) {
            throw new StorageException("Cannot store file: " + fileName, e);
        }
    }

    @Override
    public void deleteFile(String fileName) {
        try {
            Files.deleteIfExists(rootDir.resolve(fileName));
        } catch (Exception e) {
            throw new StorageException("Cannot delete file: " + fileName, e);
        }
    }

}
