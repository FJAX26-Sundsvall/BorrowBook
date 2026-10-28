package se.chasacademy.fjax26.sundsvall.service.searchservice;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.model.search.SearchQuery;
import se.chasacademy.fjax26.sundsvall.model.search.SearchTypeTranslate;
import se.chasacademy.fjax26.sundsvall.model.search.Searchable;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CombinedSearchFiltersTest {

    @Test
    public void shouldReturnEmptyListWhenServiceIsNull() {
        // Arrange
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "fake", true));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(null, searchQueries);

        // Assert
        assertTrue(searchResult.isEmpty());
    }

    @Test
    public void shouldReturnEmptyListWhenQueryListIsNull() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, null);

        // Assert
        assertTrue(searchResult.isEmpty());
    }

    @Test
    public void shouldReturnAllWhenQueryListIsEmpty() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, guitar));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, List.of());

        // Assert
        assertEquals(List.of(football, guitar), searchResult);
    }

    @Test
    public void shouldFilterOnSingleIncludeQuery() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment footballGoal = new Equipment(UUID.randomUUID(), "fakeFootball goal", "Large", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, footballGoal, guitar));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "FOOTBALL", true));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(football, footballGoal), searchResult);
    }

    @Test
    public void shouldOnlyReturnItemsMatchingAllIncludeQueries() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment tennisRacket = new Equipment(UUID.randomUUID(), "fakeTennis racket", "Light", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, tennisRacket, guitar));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYCATEGORY, "sport", true),
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "tennis", true));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(tennisRacket), searchResult);
    }

    @Test
    public void shouldRemoveItemsMatchingExcludeQuery() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);
        Equipment volvo = new Equipment(UUID.randomUUID(), "fakeVolvo", "Car", "VEHICLE_CAR", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, guitar, volvo));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYCATEGORY, "sport", false));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(guitar, volvo), searchResult);
    }

    @Test
    public void shouldCombineIncludeAndExcludeQueries() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment tennisRacket = new Equipment(UUID.randomUUID(), "fakeTennis racket", "Light", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, tennisRacket, guitar));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYCATEGORY, "sport", true),
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "football", false));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(tennisRacket), searchResult);
    }

    @Test
    public void shouldCombineIncludeAndExcludeQueriesOfSameType() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment footballGoal = new Equipment(UUID.randomUUID(), "fakeFootball goal", "Large", "SPORT", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, footballGoal));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "foot", true),
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "goal", false));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    public void shouldRequireAllIncludeQueriesOfSameType() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment footballGoal = new Equipment(UUID.randomUUID(), "fakeFootball goal", "Large", "SPORT", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, footballGoal));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "foot", true),
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "goal", true));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(footballGoal), searchResult);
    }

    @Test
    public void shouldRemoveItemsMatchingAnyExcludeQueryOfSameType() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);
        Equipment volvo = new Equipment(UUID.randomUUID(), "fakeVolvo", "Car", "VEHICLE_CAR", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, guitar, volvo));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "foot", false),
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "guitar", false));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(volvo), searchResult);
    }

    @Test
    public void shouldReturnEmptyListWhenSameTermIsIncludedAndExcluded() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, guitar));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "foot", true),
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "foot", false));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertTrue(searchResult.isEmpty());
    }

    @Test
    public void shouldIgnoreQueryWithBlankSearchTerm() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, guitar));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYCATEGORY, "sport", true),
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "   ", true));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    public void shouldIgnoreQueryWithNullSearchTerm() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "fakeGuitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football, guitar));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, null, true));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(football, guitar), searchResult);
    }

    @Test
    public void shouldReturnEmptyListWhenIncludeQueryDoesNotApplyToType() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYROLE, "admin", true));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertTrue(searchResult.isEmpty());
    }

    @Test
    public void shouldReturnAllWhenExcludeQueryDoesNotApplyToType() {
        // Arrange
        EquipmentService equipmentService = mock(EquipmentService.class);
        Equipment football = new Equipment(UUID.randomUUID(), "fakeFootball", "Round", "SPORT", null, null, null);

        when(equipmentService.getAll()).thenReturn(List.of(football));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYROLE, "admin", false));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(equipmentService, searchQueries);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    public void shouldCombineRoleAndNameQueriesForUsers() {
        // Arrange
        UserService userService = mock(UserService.class);
        User kalle = new User(UUID.randomUUID(), "fakeKalle", "kalle@mail.com", UserRole.MEMBER);
        User karin = new User(UUID.randomUUID(), "fakeKarin", "karin@mail.com", UserRole.LEADER);
        User admin = new User(UUID.randomUUID(), "fakeAdmin", "admin@mail.com", UserRole.ADMIN);

        when(userService.getAll()).thenReturn(List.of(kalle, karin, admin));

        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYNAME, "ka", true),
                new SearchQuery(SearchTypeTranslate.SEARCHABLEBYROLE, "leader", false));

        // Act
        List<Searchable> searchResult = SearchService.combinedSearchFilters(userService, searchQueries);

        // Assert
        assertEquals(List.of(kalle), searchResult);
    }
}
