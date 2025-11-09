package ui.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import core.Pool;
import core.User;
import ui.ActivePoolsController;
import ui.AppInfoController;
import ui.MainViewController;
import ui.NewPoolController;
import ui.PoolDetailsController;
import ui.PoolHistoryController;
import ui.services.api.PoolClient;

/**
 * Tests for NavigationService covering singleton pattern and view constants.
 * Navigation methods are not tested due to FXML loading requirements.
 */
class NavigationServiceTest {
    
    private NavigationService navigationService;
    
    @Mock
    private MainViewController mockMainViewController;
    
    @Mock
    private NewPoolController mockNewPoolController;
    
    @Mock
    private ActivePoolsController mockActivePoolsController;
    
    @Mock
    private PoolDetailsController mockPoolDetailsController;
    
    @Mock
    private AppInfoController mockAppInfoController;
    
    @Mock
    private PoolHistoryController mockPoolHistoryController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Get fresh instance for each test
        navigationService = NavigationService.getInstance();
    }
    
    @Test
    void testGetInstanceSingleton() {
        NavigationService instance1 = NavigationService.getInstance();
        NavigationService instance2 = NavigationService.getInstance();
        
        assertSame(instance1, instance2, "getInstance should return the same instance");
        assertNotNull(instance1, "Instance should not be null");
    }
    
    @Test
    void testViewConstants() {
        // Test that all view constants are defined correctly
        assertNotNull(NavigationService.MAIN_VIEW);
        assertNotNull(NavigationService.NEW_POOL_VIEW);
        assertNotNull(NavigationService.ACTIVE_POOLS_VIEW);
        assertNotNull(NavigationService.POOL_DETAILS_VIEW);
        assertNotNull(NavigationService.APP_INFO_VIEW);
        assertNotNull(NavigationService.POOL_HISTORY_VIEW);
        
        assertEquals("MainView", NavigationService.MAIN_VIEW);
        assertEquals("NewPoolView", NavigationService.NEW_POOL_VIEW);
        assertEquals("ActivePoolsView", NavigationService.ACTIVE_POOLS_VIEW);
        assertEquals("PoolDetailsView", NavigationService.POOL_DETAILS_VIEW);
        assertEquals("AppInfoView", NavigationService.APP_INFO_VIEW);
        assertEquals("PoolHistoryView", NavigationService.POOL_HISTORY_VIEW);
    }
    
    @Test
    void testNavigationServiceSingletonConsistency() {
        // Verify that multiple calls to getInstance return the same instance
        NavigationService service1 = NavigationService.getInstance();
        NavigationService service2 = NavigationService.getInstance();
        NavigationService service3 = NavigationService.getInstance();
        
        assertSame(service1, service2);
        assertSame(service2, service3);
        assertSame(service1, service3);
    }
    
    @Test
    void testGetPrimaryStageBeforeInitialization() {
        // The primary stage may or may not be null depending on other tests
        // This test just verifies that getPrimaryStage() doesn't throw an exception
        assertDoesNotThrow(() -> navigationService.getPrimaryStage());
    }
    
    @Test
    void testViewConstantValues() {
        // Ensure view constants have correct string values
        assertEquals("MainView", NavigationService.MAIN_VIEW);
        assertEquals("NewPoolView", NavigationService.NEW_POOL_VIEW);
        assertEquals("ActivePoolsView", NavigationService.ACTIVE_POOLS_VIEW);
        assertEquals("PoolDetailsView", NavigationService.POOL_DETAILS_VIEW);
        assertEquals("AppInfoView", NavigationService.APP_INFO_VIEW);
        assertEquals("PoolHistoryView", NavigationService.POOL_HISTORY_VIEW);
        
        // Ensure no constants are null or empty
        assertNotNull(NavigationService.MAIN_VIEW);
        assertNotNull(NavigationService.NEW_POOL_VIEW);
        assertNotNull(NavigationService.ACTIVE_POOLS_VIEW);
        assertNotNull(NavigationService.POOL_DETAILS_VIEW);
        assertNotNull(NavigationService.APP_INFO_VIEW);
        assertNotNull(NavigationService.POOL_HISTORY_VIEW);
        
        assertFalse(NavigationService.MAIN_VIEW.isEmpty());
        assertFalse(NavigationService.NEW_POOL_VIEW.isEmpty());
        assertFalse(NavigationService.ACTIVE_POOLS_VIEW.isEmpty());
        assertFalse(NavigationService.POOL_DETAILS_VIEW.isEmpty());
        assertFalse(NavigationService.APP_INFO_VIEW.isEmpty());
        assertFalse(NavigationService.POOL_HISTORY_VIEW.isEmpty());
    }
    
    @Test
    void testViewConstantsAreDifferent() {
        // Ensure each view constant has a unique value
        String[] viewNames = {
            NavigationService.MAIN_VIEW,
            NavigationService.NEW_POOL_VIEW,
            NavigationService.ACTIVE_POOLS_VIEW,
            NavigationService.POOL_DETAILS_VIEW,
            NavigationService.APP_INFO_VIEW,
            NavigationService.POOL_HISTORY_VIEW
        };
        
        // Check that no two view constants are the same
        for (int i = 0; i < viewNames.length; i++) {
            for (int j = i + 1; j < viewNames.length; j++) {
                assertNotEquals(viewNames[i], viewNames[j], 
                               "View constants should have unique values");
            }
        }
    }
    
    @Test
    void testSingletonInstancePersistsAcrossMethodCalls() {
        NavigationService service1 = NavigationService.getInstance();
        
        // Call some methods that don't modify the instance
        assertDoesNotThrow(() -> service1.getPrimaryStage());
        
        NavigationService service2 = NavigationService.getInstance();
        assertSame(service1, service2, "Singleton instance should persist");
    }
    
    @Test
    void testViewConstantsAreValidStrings() {
        // Test that view constants are valid non-null, non-empty strings
        String[] viewNames = {
            NavigationService.MAIN_VIEW,
            NavigationService.NEW_POOL_VIEW,
            NavigationService.ACTIVE_POOLS_VIEW,
            NavigationService.POOL_DETAILS_VIEW,
            NavigationService.APP_INFO_VIEW,
            NavigationService.POOL_HISTORY_VIEW
        };
        
        for (String viewName : viewNames) {
            assertNotNull(viewName, "View constant should not be null");
            assertFalse(viewName.isEmpty(), "View constant should not be empty");
            assertFalse(viewName.trim().isEmpty(), "View constant should not be whitespace only");
        }
    }
    
    @Test
    void testViewConstantsFollowNamingConvention() {
        // Test that view constants follow the expected naming pattern
        assertTrue(NavigationService.MAIN_VIEW.endsWith("View"));
        assertTrue(NavigationService.NEW_POOL_VIEW.endsWith("View"));
        assertTrue(NavigationService.ACTIVE_POOLS_VIEW.endsWith("View"));
        assertTrue(NavigationService.POOL_DETAILS_VIEW.endsWith("View"));
        assertTrue(NavigationService.APP_INFO_VIEW.endsWith("View"));
        assertTrue(NavigationService.POOL_HISTORY_VIEW.endsWith("View"));
    }
    
    @Test
    void testInitializeControllerMainView() throws Exception {
        Method initializeController = NavigationService.class.getDeclaredMethod("initializeController", String.class, Object.class);
        initializeController.setAccessible(true);
        
        // Test MainViewController initialization
        initializeController.invoke(navigationService, NavigationService.MAIN_VIEW, mockMainViewController);
        
        verify(mockMainViewController).setNavigationService(navigationService);
    }
    
    @Test
    void testInitializeControllerNewPoolView() throws Exception {
        Method initializeController = NavigationService.class.getDeclaredMethod("initializeController", String.class, Object.class);
        initializeController.setAccessible(true);
        
        // Test NewPoolController initialization
        initializeController.invoke(navigationService, NavigationService.NEW_POOL_VIEW, mockNewPoolController);
        
        verify(mockNewPoolController).setNavigationService(navigationService);
        verify(mockNewPoolController).setPoolClient(any(PoolClient.class));
    }
    
    @Test
    void testInitializeControllerActivePoolsView() throws Exception {
        Method initializeController = NavigationService.class.getDeclaredMethod("initializeController", String.class, Object.class);
        initializeController.setAccessible(true);
        
        // Test ActivePoolsController initialization
        initializeController.invoke(navigationService, NavigationService.ACTIVE_POOLS_VIEW, mockActivePoolsController);
        
        verify(mockActivePoolsController).setNavigationService(navigationService);
        verify(mockActivePoolsController).setPoolClient(any(PoolClient.class));
    }
    
    @Test
    void testInitializeControllerPoolDetailsView() throws Exception {
        Method initializeController = NavigationService.class.getDeclaredMethod("initializeController", String.class, Object.class);
        initializeController.setAccessible(true);
        
        // Test PoolDetailsController initialization
        initializeController.invoke(navigationService, NavigationService.POOL_DETAILS_VIEW, mockPoolDetailsController);
        
        verify(mockPoolDetailsController).setNavigationService(navigationService);
        verify(mockPoolDetailsController).setPoolClient(any(PoolClient.class));
    }
    
    @Test
    void testInitializeControllerAppInfoView() throws Exception {
        Method initializeController = NavigationService.class.getDeclaredMethod("initializeController", String.class, Object.class);
        initializeController.setAccessible(true);
        
        // Test AppInfoController initialization
        initializeController.invoke(navigationService, NavigationService.APP_INFO_VIEW, mockAppInfoController);
        
        verify(mockAppInfoController).setNavigationService(navigationService);
    }
    
    @Test
    void testInitializeControllerPoolHistoryView() throws Exception {
        Method initializeController = NavigationService.class.getDeclaredMethod("initializeController", String.class, Object.class);
        initializeController.setAccessible(true);
        
        // Test PoolHistoryController initialization
        initializeController.invoke(navigationService, NavigationService.POOL_HISTORY_VIEW, mockPoolHistoryController);
        
        verify(mockPoolHistoryController).setNavigationService(navigationService);
        verify(mockPoolHistoryController).setPoolClient(any(PoolClient.class));
    }
    
    @Test
    void testInitializeControllerUnknownView() throws Exception {
        Method initializeController = NavigationService.class.getDeclaredMethod("initializeController", String.class, Object.class);
        initializeController.setAccessible(true);
        
        // Test unknown view name - should not crash
        assertDoesNotThrow(() -> {
            try {
                initializeController.invoke(navigationService, "UnknownView", mockMainViewController);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        
        // Should not call any methods on the controller
        verifyNoInteractions(mockMainViewController);
    }
    
    @Test
    void testInitializeControllerWrongControllerType() throws Exception {
        Method initializeController = NavigationService.class.getDeclaredMethod("initializeController", String.class, Object.class);
        initializeController.setAccessible(true);
        
        // Test passing wrong controller type - should not crash
        assertDoesNotThrow(() -> {
            try {
                initializeController.invoke(navigationService, NavigationService.MAIN_VIEW, "NotAController");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
    
    @Test
    void testSetupControllerWithDataPoolDetailsView() throws Exception {
        Method setupControllerWithData = NavigationService.class.getDeclaredMethod("setupControllerWithData", String.class, Object.class, Object.class);
        setupControllerWithData.setAccessible(true);
        
        // Create test pool data
        List<User> users = List.of(new User("1", "Alice"), new User("2", "Bob"));
        Pool testPool = new Pool("test-pool", "Test Pool", users);
        
        // Test PoolDetailsController data setup
        setupControllerWithData.invoke(navigationService, NavigationService.POOL_DETAILS_VIEW, mockPoolDetailsController, testPool);
        
        verify(mockPoolDetailsController).setCurrentPool(testPool);
    }
    
    @Test
    void testSetupControllerWithDataActivePoolsView() throws Exception {
        Method setupControllerWithData = NavigationService.class.getDeclaredMethod("setupControllerWithData", String.class, Object.class, Object.class);
        setupControllerWithData.setAccessible(true);
        
        // Test ActivePoolsController data setup
        setupControllerWithData.invoke(navigationService, NavigationService.ACTIVE_POOLS_VIEW, mockActivePoolsController, null);
        
        verify(mockActivePoolsController).loadAndDisplayActivePools();
    }
    
    @Test
    void testSetupControllerWithDataNewPoolView() throws Exception {
        Method setupControllerWithData = NavigationService.class.getDeclaredMethod("setupControllerWithData", String.class, Object.class, Object.class);
        setupControllerWithData.setAccessible(true);
        
        // Test NewPoolController data setup
        setupControllerWithData.invoke(navigationService, NavigationService.NEW_POOL_VIEW, mockNewPoolController, null);
        
        verify(mockNewPoolController).cleanForm();
    }
    
    @Test
    void testSetupControllerWithDataPoolHistoryView() throws Exception {
        Method setupControllerWithData = NavigationService.class.getDeclaredMethod("setupControllerWithData", String.class, Object.class, Object.class);
        setupControllerWithData.setAccessible(true);
        
        // Test PoolHistoryController data setup
        setupControllerWithData.invoke(navigationService, NavigationService.POOL_HISTORY_VIEW, mockPoolHistoryController, null);
        
        verify(mockPoolHistoryController).loadAndDisplayHistory();
    }
    
    @Test
    void testSetupControllerWithDataUnknownView() throws Exception {
        Method setupControllerWithData = NavigationService.class.getDeclaredMethod("setupControllerWithData", String.class, Object.class, Object.class);
        setupControllerWithData.setAccessible(true);
        
        // Test unknown view name - should not crash
        assertDoesNotThrow(() -> {
            try {
                setupControllerWithData.invoke(navigationService, "UnknownView", mockMainViewController, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        
        // Should not call any methods on the controller
        verifyNoInteractions(mockMainViewController);
    }
    
    @Test
    void testSetupControllerWithDataPoolDetailsViewWrongDataType() throws Exception {
        Method setupControllerWithData = NavigationService.class.getDeclaredMethod("setupControllerWithData", String.class, Object.class, Object.class);
        setupControllerWithData.setAccessible(true);
        
        // Test PoolDetailsController with wrong data type - should not crash
        assertDoesNotThrow(() -> {
            try {
                setupControllerWithData.invoke(navigationService, NavigationService.POOL_DETAILS_VIEW, mockPoolDetailsController, "NotAPool");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        
        // Should not call setCurrentPool since data is not a Pool
        verify(mockPoolDetailsController, never()).setCurrentPool(any());
    }
    
    @Test
    void testSetupControllerWithDataPoolDetailsViewWrongControllerType() throws Exception {
        Method setupControllerWithData = NavigationService.class.getDeclaredMethod("setupControllerWithData", String.class, Object.class, Object.class);
        setupControllerWithData.setAccessible(true);
        
        // Create test pool data
        List<User> users = List.of(new User("1", "Alice"));
        Pool testPool = new Pool("test-pool", "Test Pool", users);
        
        // Test with wrong controller type - should not crash
        assertDoesNotThrow(() -> {
            try {
                setupControllerWithData.invoke(navigationService, NavigationService.POOL_DETAILS_VIEW, "NotAController", testPool);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
}