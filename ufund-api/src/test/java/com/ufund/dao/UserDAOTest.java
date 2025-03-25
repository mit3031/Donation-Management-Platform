package com.ufund.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ufund.dao.UserDAO;
import com.ufund.models.User;
import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class UserDAOTest {

    /**
     * Utility method to set the 'userFile' field in UserDAO via reflection
     * @Author Spencer Griebel
     * @param userDAO UserDAO class that is being tested in this file
     * @param file File object to set the userFile field to
     * @throws Exception
     */
    private void setUserFile(UserDAO userDAO, File file) throws Exception {
        Field userFileField = UserDAO.class.getDeclaredField("userFile");
        userFileField.setAccessible(true);
        userFileField.set(userDAO, file);
    }

    /**
     * Test when the file contains a valid JSON record matching the username.
     * @Author Spencer Griebel
     * @param tempDir Temporary directory for creating test files
     * @throws Exception 
     */
    @Test
    public void testGetUserFound(@TempDir Path tempDir) throws Exception {
        // Create a temporary file with one valid JSON line for "testUser"
        File tempFile = tempDir.resolve("Users.txt").toFile();
        String jsonLine = "{\"UserId\":42, \"Username\":\"testUser\", \"Role\":1}";
        Files.write(tempFile.toPath(), jsonLine.getBytes(StandardCharsets.UTF_8));

        UserDAO userDAO = new UserDAO();
        setUserFile(userDAO, tempFile);

        // Act
        User user = userDAO.getUser("testUser");

        // Assert
        assertNotNull(user);
        assertEquals("testUser", user.getUsername());
        assertEquals(42, user.getUserId());
        assertEquals(1, user.getRole());
    }

    /**
     * Test when the file contains valid JSON but no matching username.
     * @Author Spencer Griebel
     * @param tempDir Temporary directory for creating test files
     * @throws Exception
     */
    @Test
    public void testGetUserNotFound(@TempDir Path tempDir) throws Exception {
        // Arrange: Create a temporary file with a JSON line for a different user.
        File tempFile = tempDir.resolve("Users.txt").toFile();
        String jsonLine = "{\"UserId\":42, \"Username\":\"otherUser\", \"Role\":1}";
        Files.write(tempFile.toPath(), jsonLine.getBytes(StandardCharsets.UTF_8));

        UserDAO userDAO = new UserDAO();
        setUserFile(userDAO, tempFile);

        // Act
        User user = userDAO.getUser("testUser");

        // Assert
        assertNull(user);
    }

    /**
     * Test when the file is empty.
     * @Author Spencer Griebel
     * @param tempDir Temporary directory for creating test files
     */
    @Test
    public void testGetUserEmptyFile(@TempDir Path tempDir) throws Exception {
        // Arrange: Create an empty temporary file.
        File tempFile = tempDir.resolve("Users.txt").toFile();
        Files.write(tempFile.toPath(), "".getBytes(StandardCharsets.UTF_8));

        UserDAO userDAO = new UserDAO();
        setUserFile(userDAO, tempFile);

        // Act
        User user = userDAO.getUser("testUser");

        // Assert
        assertNull(user);
    }

    /**
     * Test when the JSON data is malformed.
     * @Author Spencer Griebel
     * @param tempDir Temporary directory for creating test files
     * @throws Exception
     */
    @Test
    public void testGetUserMalformedJson(@TempDir Path tempDir) throws Exception {
        // Arrange: Create a temporary file with invalid JSON.
        File tempFile = tempDir.resolve("Users.txt").toFile();
        String invalidJson = "not a json";
        Files.write(tempFile.toPath(), invalidJson.getBytes(StandardCharsets.UTF_8));

        UserDAO userDAO = new UserDAO();
        setUserFile(userDAO, tempFile);

        // Act & Assert: Expect a JsonProcessingException when trying to parse the invalid JSON.
        assertThrows(JsonProcessingException.class, () -> userDAO.getUser("testUser"));
    }

    /**
     * Test when the underlying file is not found.
     * @Author Spencer Griebel
     * @throws Exception
     */
    @Test
    public void testGetUserFileNotFound() throws Exception {
        // Arrange: Create a UserDAO and override its userFile to point to a non-existing file.
        UserDAO userDAO = new UserDAO();
        File nonExistentFile = new File("nonexistentfile.txt");
        // Ensure the file doesn't exist.
        if (nonExistentFile.exists()) {
            nonExistentFile.delete();
        }
        setUserFile(userDAO, nonExistentFile);

        // Act & Assert: Expect a FileNotFoundException.
        assertThrows(FileNotFoundException.class, () -> userDAO.getUser("testUser"));
    }

    @Test
    public void testCreateUser() throws Exception{
        UserDAO userDAO = new UserDAO();
        User user = new User("karam",1);
        assertTrue(userDAO.createUser(user));
    }
    @Test
    public void testGetUser() throws Exception{
        UserDAO userDAO = new UserDAO();
        User user = new User("karam",1);
        userDAO.createUser(user);
        User userGet = userDAO.getUser(user.getUsername());
        assertNotNull(userGet);
    }
    // @Test
    // public void testAddBalance() throws Exception{
    //     UserDAO userDAO = new UserDAO();
    //     File userFile = new File("data/Users.txt");
    //     setUserFile(userDAO, userFile);
    //     User user = new User("karam",1);
    //     userDAO.createUser(user);
    //     assertNotNull(userDAO.getUser("karam"));
    //     assertTrue(userDAO.removeBalance("karam", userDAO.getUser("karam").getBalance()));
    //     assertTrue(userDAO.addBalance("karam", 100));
    //     assertEquals(100, userDAO.getUser("karam").getBalance());
    // }
}
