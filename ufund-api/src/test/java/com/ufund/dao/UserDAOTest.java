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
    private final String userPath = "data/Users.txt";
    private final String tempUserPath = "data/TempUsers.txt";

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
        String jsonLine = "{\"userID\":42, \"username\":\"testUser\", \"role\":1,\"balance\":0.0}";
        Files.write(tempFile.toPath(), jsonLine.getBytes(StandardCharsets.UTF_8));

        //UserDAO userDAO = new UserDAO();
        setUserFile(userDAO, tempFile);

        // Act
        User user = userDAO.getUser(42);

        // Assert
        assertNotNull(user);
        assertEquals("testUser", user.getUsername());
        assertEquals(42, user.getUserID());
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
        String jsonLine = "{\"userID\":42, \"username\":\"otherUser\", \"role\":1,\"balance\":0.0}";
        Files.write(tempFile.toPath(), jsonLine.getBytes(StandardCharsets.UTF_8));

        //UserDAO userDAO = new UserDAO();
        setUserFile(userDAO, tempFile);

        // Act
        User user = userDAO.getUser(41);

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
        User user = userDAO.getUser(41);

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
        assertThrows(JsonProcessingException.class, () -> userDAO.getUser(41));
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
        assertThrows(FileNotFoundException.class, () -> userDAO.getUser(41));
    }

    /**
     * Tests createUser(). Adds two new users and checks if they are created in the DAO
     * and that their userIDs are unique.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testCreateUser() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);
        userDAO.createUser(user);
        User user2 = new User(2, "vittoria",1);
        userDAO.createUser(user2);
        assertNotEquals(userDAO.getUser(user.getUserID()).getUserID(), userDAO.getUser(user2.getUserID()).getUserID());
    }

    /**
     * Tests that createUser() returns false when trying to create a user
     * with an already existing username.
     * @throws Exception
     * @author Maximillian K. Beale
    
    @Test
    public void testCreateUser_SameName() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);
        userDAO.createUser(user);
        User user2 = new User(1, "karam",1);
        userDAO.createUser(user2);
    }
    */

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
        User user = new User(1, "karam",1);
        userDAO.createUser(user);
        User userGet = userDAO.getUser(user.getUserID());
        assertNotNull(userGet);
    }

    /**
     * Tests that getBalance() returns the user's balance.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testGetBalance() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);
        userDAO.createUser(user);

        assertEquals(0,userDAO.getBalance(user.getUserID()));
    }

    /**
     * Tests that getBalance() returns null when passed an invalid user.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testGetBalance_InvalidUser() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);

        assertNull(userDAO.getUser(user.getUserID()));
        assertNull(userDAO.getBalance(user.getUserID()));
    }

    /**
     * Tests that a valid user is removed.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testRemoveUser() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);
        userDAO.createUser(user);

        assertTrue(userDAO.removeUser(user.getUserID()));
        assertNull(userDAO.getUser(user.getUserID()));
    }

    /**
     * Tests that removeUser() returns null when passed an invalid user.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testRemoveUser_InvalidUser() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);

        assertNull(userDAO.getUser(user.getUserID()));
        assertFalse(userDAO.removeUser(user.getUserID()));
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
        User user = new User(1, "karam",1);
        userDAO.createUser(user);
        assertNotNull(userDAO.getUser(user.getUserID()));
        if(userDAO.getUser(user.getUserID()).getBalance()>0){
            assertTrue(userDAO.deductBalance(user.getUserID(), userDAO.getUser(user.getUserID()).getBalance()));
        }
        assertTrue(userDAO.addBalance(user.getUserID(), 100));
        assertEquals(100, userDAO.getUser(user.getUserID()).getBalance());
    }

    /**
     * Tests that the addBalance() function will not add funds to a manager.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testAddBalance_Admin() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(2, "admin",2);
        userDAO.createUser(user);
        assertNotNull(userDAO.getUser(user.getUserID()));
        assertFalse(userDAO.addBalance(user.getUserID(), 100));
    }

    /**
     * Tests that addBalance() returns false when the user does not exist
     * or if the provided username is null.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testAddBalance_InvalidUser() throws Exception{
        assertFalse(userDAO.addBalance(41,100));
        //assertFalse(userDAO.addBalance(null,100));
    }

    /**
     * Tests that deductBalance() returns false when the amount provided is negative.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testAddBalance_NegativeAmount() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);
        userDAO.createUser(user);
        assertFalse(userDAO.addBalance(user.getUserID(), -100));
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
        User user = new User(1, "karam",1);
        userDAO.createUser(user);
        assertNotNull(userDAO.getUser(user.getUserID()));
        if(userDAO.getUser(user.getUserID()).getBalance()>0){
            assertTrue(userDAO.deductBalance(user.getUserID(), userDAO.getUser(user.getUserID()).getBalance()));
        }
        assertTrue(userDAO.addBalance(user.getUserID(), 200));
        assertTrue(userDAO.deductBalance(user.getUserID(), 100));
        assertEquals(100, userDAO.getUser(user.getUserID()).getBalance());
    }

    /**
     * Tests that deductBalance() will return false when the amount being deducted is greater than the balance.
     * @throws Exception
     */
    @Test
    public void testDeductBalance_NegativeBalance() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);
        userDAO.createUser(user);
        assertNotNull(userDAO.getUser(user.getUserID()));
        if(userDAO.getUser(user.getUserID()).getBalance()>0){
            assertTrue(userDAO.deductBalance(user.getUserID(), userDAO.getUser(user.getUserID()).getBalance()));
        }
        assertTrue(userDAO.addBalance(user.getUserID(), 200));
        assertFalse(userDAO.deductBalance(user.getUserID(), 300));
        assertEquals(200, userDAO.getBalance(user.getUserID()));
    }

    /**
     * Tests that deductBalance() returns false when a user does not exist
     * or if the provided username is null.
     * @throws Exception
     */
    @Test
    public void testDeductBalance_NoUser() throws Exception{
        assertNull(userDAO.getUser(290));
        assertFalse(userDAO.deductBalance(290, 100));
        // assertFalse(userDAO.deductBalance(null, 100));
    }
    
    /**
     * Tests that deductBalance() returns false when the amount provided is negative.
     * @throws Exception
     * @author Maximillian K. Beale
     */
    @Test
    public void testDeductBalance_NegativeAmount() throws Exception{
        File userFile = new File("data/Users.txt");
        setUserFile(userDAO, userFile);
        User user = new User(1, "karam",1);
        userDAO.createUser(user);
        assertFalse(userDAO.deductBalance(user.getUserID(), -100));
    }
}
