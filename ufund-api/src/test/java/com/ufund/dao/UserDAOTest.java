package com.ufund.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ufund.dao.UserDAO;
import com.ufund.models.User;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class UserDAOTest {

    //set-up
    private UserDAO userDAO; //mock DAO
    //file paths
    private final String userPath = "data/Baskets.txt";
    private final String tempUserPath = "data/TempBaskets.txt";

    @BeforeEach
    void setUp() throws IOException{
        userDAO = new UserDAO();
        clearFiles();
        clearTempFiles();
    }
    
    /**
     * Clears the content of the Needs.txt file or creates it if it doesn't exist.
     * @throws IOException Throws an exception if the file cannot be created or written to.
     */
    private void clearFiles() throws IOException {
        File file = new File(userPath);
        if (file.exists()) {
            new BufferedWriter(new FileWriter(file, false)).close();
        } else {
            file.getParentFile().mkdirs();
            file.createNewFile();
        }
    }
    
    /**
     * Clears the content of the TempNeeds.txt file or creates it if it doesn't exist.
     */
    private void clearTempFiles() {
        File file = new File(tempUserPath);
        if (file.exists()) {
            file.delete();
        }
    }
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
        String jsonLine = "{\"userId\":42, \"username\":\"testUser\", \"role\":1,\"balance\":0.0}";
        Files.write(tempFile.toPath(), jsonLine.getBytes(StandardCharsets.UTF_8));

        //UserDAO userDAO = new UserDAO();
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
        String jsonLine = "{\"userId\":42, \"username\":\"otherUser\", \"role\":1,\"balance\":0.0}";
        Files.write(tempFile.toPath(), jsonLine.getBytes(StandardCharsets.UTF_8));

        //UserDAO userDAO = new UserDAO();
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

        //UserDAO userDAO = new UserDAO();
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

        //UserDAO userDAO = new UserDAO();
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
        //UserDAO userDAO = new UserDAO();
        File nonExistentFile = new File("nonexistentfile.txt");
        // Ensure the file doesn't exist.
        if (nonExistentFile.exists()) {
            nonExistentFile.delete();
        }
        setUserFile(userDAO, nonExistentFile);

        // Act & Assert: Expect a FileNotFoundException.
        assertThrows(FileNotFoundException.class, () -> userDAO.getUser("testUser"));
    }
    /**
     * Tests the getUser() function. Uploads a local user to the DAO, then
     * checks the username of the retrieved user
     * against the username of the local user.
     * @throws Exception
     * @Author Maximillian K. Beale
     */
    @Test
    public void testGetUser() throws Exception{
        //UserDAO userDAO = new UserDAO();
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User("karam",1);
        userDAO.createUser(user);
        User userGet = userDAO.getUser(user.getUsername());
        assertNotNull(userGet);
    }

    /**
     * Tests that the addBalance() properly updates the balance. 
     * Ensures the user's balance is 0, then
     * adds 100 to the balance.
     * @throws Exception
     * @Author Maximillian K. Beale
     */
    @Test
    public void testAddBalance() throws Exception{
        //UserDAO userDAO = new UserDAO();
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User("karam",1);
        userDAO.createUser(user);
        assertNotNull(userDAO.getUser("karam"));
        assertTrue(userDAO.deductBalance("karam", userDAO.getUser("karam").getBalance()));
        assertTrue(userDAO.addBalance("karam", 100));
        assertEquals(100, userDAO.getUser("karam").getBalance());
    }
    
    /**
     * Tests that the deductBalance() properly updates the balance. 
     * Ensures the user's balance is 0, then
     * adds 200 to the balance before subtracting 100.
     * @throws Exception
     * @Author Maximillian K. Beale
     */
    @Test
    public void testDeductBalance() throws Exception{
        //UserDAO userDAO = new UserDAO();
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User("karam",1);
        userDAO.createUser(user);
        assertNotNull(userDAO.getUser("karam"));
        assertTrue(userDAO.deductBalance("karam", userDAO.getUser("karam").getBalance()));
        assertTrue(userDAO.addBalance("karam", 200));
        assertTrue(userDAO.deductBalance(user.getUsername(), 100));
        assertEquals(100, userDAO.getUser(user.getUsername()).getBalance());
    }
    
}
