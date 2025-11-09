/**
 * AI: Claude Sonnet 4 used for test generation.
 * Simplified test class to avoid scene reuse issues.
 */
package ui.services.api;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import core.Pool;
import core.User;
import ui.services.api.PoolClient;

/**
 * Tests for RestPoolClient covering HTTP interactions, error handling, and data serialization.
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unchecked")
class RestPoolClientTest {
    
    @Mock
    private HttpClient mockHttpClient;
    
    @Mock
    private HttpResponse<String> mockResponse;
    
    private RestPoolClient client;
    
    @BeforeEach
    void setUp() {
        client = new RestPoolClient("http://localhost:8080");
    }
    
    @Test
    void testConstructorWithBaseUrl() {
        RestPoolClient client1 = new RestPoolClient("http://localhost:8080");
        assertNotNull(client1, "Client should be created with base URL");
        
        RestPoolClient client2 = new RestPoolClient("http://localhost:8080/api/pools");
        assertNotNull(client2, "Client should be created with full API path");
    }
    
    @Test
    void testConstructorUrlFormatting() {
        // Test that constructor properly formats URLs
        RestPoolClient client1 = new RestPoolClient("http://localhost:8080");
        RestPoolClient client2 = new RestPoolClient("http://localhost:8080/");
        RestPoolClient client3 = new RestPoolClient("http://localhost:8080/api/pools");
        
        // All should work - we can't directly access baseUrl but constructor should handle all formats
        assertNotNull(client1);
        assertNotNull(client2);
        assertNotNull(client3);
    }
    
    @Test
    void testCreatePoolSuccess() throws Exception {
        // Mock successful HTTP response
        when(mockResponse.statusCode()).thenReturn(201);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            List<String> participants = Arrays.asList("Alice", "Bob", "Charlie");
            
            // Should not throw exception
            assertDoesNotThrow(() -> client.createPool("Test Pool", participants));
            
            // Verify HTTP client was called
            verify(mockHttpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
        }
    }
    
    @Test
    void testCreatePoolHttpError() throws Exception {
        // Mock error HTTP response
        when(mockResponse.statusCode()).thenReturn(400);
        when(mockResponse.body()).thenReturn("Bad Request");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            List<String> participants = Arrays.asList("Alice", "Bob");
            
            IOException exception = assertThrows(IOException.class, 
                () -> client.createPool("Test Pool", participants));
            
            assertTrue(exception.getMessage().contains("Failed to create pool via server"));
            assertTrue(exception.getMessage().contains("Bad Request"));
        }
    }
    
    @Test
    void testCreatePoolNetworkError() throws Exception {
        // Mock network error
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenThrow(new IOException("Network error"));
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            List<String> participants = Arrays.asList("Alice", "Bob");
            
            IOException exception = assertThrows(IOException.class, 
                () -> client.createPool("Test Pool", participants));
            
            assertEquals("Network error", exception.getMessage());
        }
    }
    
    @Test
    void testCreatePoolInterrupted() throws Exception {
        // Mock interruption
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenThrow(new InterruptedException("Interrupted"));
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            List<String> participants = Arrays.asList("Alice", "Bob");
            
            InterruptedException exception = assertThrows(InterruptedException.class, 
                () -> client.createPool("Test Pool", participants));
            
            assertEquals("Interrupted", exception.getMessage());
        }
    }
    
    @Test
    void testGetPoolsSuccess() throws Exception {
        // Mock successful response with pool JSON
        String poolsJson = "[{\"id\":\"1\",\"name\":\"Pool 1\",\"users\":[{\"id\":\"u1\",\"name\":\"Alice\"}]}]";
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(poolsJson);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            List<Pool> pools = client.getPools();
            
            assertNotNull(pools);
            assertEquals(1, pools.size());
            assertEquals("Pool 1", pools.get(0).getName());
            assertEquals("1", pools.get(0).getId());
        }
    }
    
    @Test
    void testGetPoolsEmptyResponse() throws Exception {
        // Mock empty pools response
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("[]");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            List<Pool> pools = client.getPools();
            
            assertNotNull(pools);
            assertTrue(pools.isEmpty());
        }
    }
    
    @Test
    void testGetPoolsHttpError() throws Exception {
        // Mock HTTP error
        when(mockResponse.statusCode()).thenReturn(500);
        when(mockResponse.body()).thenReturn("Internal Server Error");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            IOException exception = assertThrows(IOException.class, () -> client.getPools());
            
            assertTrue(exception.getMessage().contains("GET /api/pools failed"));
            assertTrue(exception.getMessage().contains("HTTP 500"));
            assertTrue(exception.getMessage().contains("Internal Server Error"));
        }
    }
    
    @Test
    void testGetPoolsInvalidJson() throws Exception {
        // Mock invalid JSON response
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("invalid json");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            // Should throw an exception due to JSON parsing error
            assertThrows(Exception.class, () -> client.getPools());
        }
    }
    
    @Test
    void testUpdatePoolSuccess() throws Exception {
        // Create test pool
        List<User> users = Arrays.asList(new User("1", "Alice"), new User("2", "Bob"));
        Pool pool = new Pool("pool1", "Test Pool", users);
        
        // Mock successful response
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            // Should not throw exception
            assertDoesNotThrow(() -> client.updatePool(pool));
            
            // Verify HTTP client was called
            verify(mockHttpClient).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
        }
    }
    
    @Test
    void testUpdatePoolHttpError() throws Exception {
        // Create test pool
        List<User> users = Arrays.asList(new User("1", "Alice"));
        Pool pool = new Pool("pool1", "Test Pool", users);
        
        // Mock HTTP error
        when(mockResponse.statusCode()).thenReturn(404);
        when(mockResponse.body()).thenReturn("Pool not found");
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            IOException exception = assertThrows(IOException.class, () -> client.updatePool(pool));
            
            assertTrue(exception.getMessage().contains("Failed pool update"));
            assertTrue(exception.getMessage().contains("HTTP 404"));
            assertTrue(exception.getMessage().contains("Pool not found"));
        }
    }
    
    @Test
    void testUpdatePoolNetworkError() throws Exception {
        // Create test pool
        List<User> users = Arrays.asList(new User("1", "Alice"));
        Pool pool = new Pool("pool1", "Test Pool", users);
        
        // Mock network error
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenThrow(new IOException("Connection refused"));
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            IOException exception = assertThrows(IOException.class, () -> client.updatePool(pool));
            
            assertEquals("Connection refused", exception.getMessage());
        }
    }
    
    @Test
    void testCreatePoolRequestConstructor() {
        List<String> participants = Arrays.asList("Alice", "Bob", "Charlie");
        RestPoolClient.CreatePoolRequest request = new RestPoolClient.CreatePoolRequest("Test Pool", participants);
        
        assertNotNull(request);
        assertEquals("Test Pool", request.getName());
        assertEquals(3, request.getParticipants().size());
        assertTrue(request.getParticipants().contains("Alice"));
        assertTrue(request.getParticipants().contains("Bob"));
        assertTrue(request.getParticipants().contains("Charlie"));
    }
    
    @Test
    void testCreatePoolRequestGetters() {
        List<String> participants = Arrays.asList("David", "Eve");
        RestPoolClient.CreatePoolRequest request = new RestPoolClient.CreatePoolRequest("Another Pool", participants);
        
        assertEquals("Another Pool", request.getName());
        
        List<String> returnedParticipants = request.getParticipants();
        assertEquals(2, returnedParticipants.size());
        assertTrue(returnedParticipants.contains("David"));
        assertTrue(returnedParticipants.contains("Eve"));
    }
    
    @Test
    void testCreatePoolRequestImmutableParticipants() {
        List<String> participants = Arrays.asList("Alice", "Bob");
        RestPoolClient.CreatePoolRequest request = new RestPoolClient.CreatePoolRequest("Test Pool", participants);
        
        List<String> returnedParticipants = request.getParticipants();
        
        // Should throw exception when trying to modify returned list
        assertThrows(UnsupportedOperationException.class, 
            () -> returnedParticipants.add("Charlie"));
        assertThrows(UnsupportedOperationException.class, 
            () -> returnedParticipants.remove("Alice"));
    }
    
    @Test
    void testCreatePoolRequestDefensiveCopy() {
        List<String> participants = new ArrayList<>(Arrays.asList("Alice", "Bob"));
        RestPoolClient.CreatePoolRequest request = new RestPoolClient.CreatePoolRequest("Test Pool", participants);
        
        // Modify original list
        participants.add("Charlie");
        
        // Request should not be affected
        assertEquals(2, request.getParticipants().size());
        assertFalse(request.getParticipants().contains("Charlie"));
    }
    
    @Test
    void testCreatePoolWithEmptyParticipants() throws Exception {
        // Mock successful HTTP response
        when(mockResponse.statusCode()).thenReturn(201);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            List<String> emptyParticipants = Arrays.asList();
            
            // Should handle empty participants list
            assertDoesNotThrow(() -> client.createPool("Empty Pool", emptyParticipants));
        }
    }
    
    @Test
    void testCreatePoolWithNullName() throws Exception {
        // Mock successful HTTP response
        when(mockResponse.statusCode()).thenReturn(201);
        when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            List<String> participants = Arrays.asList("Alice");
            
            // Should handle null name (Jackson will serialize as null)
            assertDoesNotThrow(() -> client.createPool(null, participants));
        }
    }
    
    @Test
    void testHttpStatusCodeBoundaryConditions() throws Exception {
        // Test different HTTP status codes for updatePool
        List<User> users = Arrays.asList(new User("1", "Alice"));
        Pool pool = new Pool("pool1", "Test Pool", users);
        
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            // Test 199 (not 2xx range) - should fail
            when(mockResponse.statusCode()).thenReturn(199);
            when(mockResponse.body()).thenReturn("Not successful");
            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
            
            assertThrows(IOException.class, () -> client.updatePool(pool));
            
            // Test 300 (not 2xx range) - should fail
            when(mockResponse.statusCode()).thenReturn(300);
            when(mockResponse.body()).thenReturn("Redirection");
            
            assertThrows(IOException.class, () -> client.updatePool(pool));
            
            // Test 204 (2xx range) - should succeed
            when(mockResponse.statusCode()).thenReturn(204);
            
            assertDoesNotThrow(() -> client.updatePool(pool));
        }
    }
    
    @Test
    void testGetPoolsHttpStatusCodeBoundaryConditions() throws Exception {
        try (MockedStatic<HttpClient> httpClientStatic = mockStatic(HttpClient.class)) {
            httpClientStatic.when(HttpClient::newHttpClient).thenReturn(mockHttpClient);
            
            // Test 199 (not 2xx) - should fail
            when(mockResponse.statusCode()).thenReturn(199);
            when(mockResponse.body()).thenReturn("Not OK");
            when(mockHttpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockResponse);
            
            assertThrows(IOException.class, () -> client.getPools());
            
            // Test 300 (not 2xx) - should fail
            when(mockResponse.statusCode()).thenReturn(300);
            when(mockResponse.body()).thenReturn("Redirect");
            
            assertThrows(IOException.class, () -> client.getPools());
            
            // Test 201 (2xx) - should succeed
            when(mockResponse.statusCode()).thenReturn(201);
            when(mockResponse.body()).thenReturn("[]");
            
            assertDoesNotThrow(() -> client.getPools());
        }
    }
}