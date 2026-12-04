package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.doj0.domain.enums.SortOrder;
import com.doj0.domain.enums.StockMovementType;
import com.doj0.domain.model.StockMovement;
import com.doj0.dto.input.CreateMovementDto;
import com.doj0.exception.StockMovementNotFoundException;
import com.doj0.repository.StockMovementRepository;

public class StockMovementServiceTest {

    private static final LocalDateTime BASE_TIME =
        LocalDateTime.of(2025, 1, 1, 12, 0);

    private StockMovementRepository movementRepository;
    private StockMovementService stockMovementService;

    @BeforeEach
    void setUp() {
        movementRepository = new StockMovementRepository();
        stockMovementService = new StockMovementService(movementRepository);
    }

    @Test
    void getAllMovements_shouldReturnSortedByTimestampAscending() {
        saveMovement(
            "MVNT-00002", "SKU-1", StockMovementType.STOCK_IN,
            5, BASE_TIME.plusDays(1)
        );
        saveMovement(
            "MVNT-00001", "SKU-1", StockMovementType.STOCK_OUT,
            3, BASE_TIME
        );

        List<String> result = stockMovementService.getAllMovements()
            .stream()
            .map(StockMovement::getMovementId)
            .toList();

        assertEquals(List.of("MVNT-00001", "MVNT-00002"), result);
    }

    @Test
    void getAllMovements_shouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertTrue(stockMovementService.getAllMovements().isEmpty());
    }

    @ParameterizedTest
    @EnumSource(SortOrder.class)
    void getMovementsByTimestamp_shouldSortByOrder(SortOrder order) {
        saveMovement(
            "MVNT-00001", "SKU-1", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );
        saveMovement(
            "MVNT-00002", "SKU-1", StockMovementType.STOCK_OUT,
            3, BASE_TIME.plusDays(1)
        );

        List<String> expected = order == SortOrder.ASC
            ? List.of("MVNT-00001", "MVNT-00002")
            : List.of("MVNT-00002", "MVNT-00001");

        List<String> result = stockMovementService
            .getMovementsByTimestamp(order)
            .stream()
            .map(StockMovement::getMovementId)
            .toList();

        assertEquals(expected, result);
    }

    @Test
    void getMovementsByTimestamp_shouldDefaultToAscendingWhenOrderIsNull() {
        saveMovement(
            "MVNT-00001", "SKU-1", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );
        saveMovement(
            "MVNT-00002", "SKU-1", StockMovementType.STOCK_OUT,
            3, BASE_TIME.plusDays(1)
        );

        List<String> result = stockMovementService
            .getMovementsByTimestamp(null)
            .stream()
            .map(StockMovement::getMovementId)
            .toList();

        assertEquals(List.of("MVNT-00001", "MVNT-00002"), result);
    }

    @Test
    void getMovementsByTimestamp_shouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertTrue(
            stockMovementService.getMovementsByTimestamp(SortOrder.ASC)
                .isEmpty()
        );
    }

    @Test
    void getProductMovementHistory_shouldReturnOnlyMovementsForSku() {
        saveMovement(
            "MVNT-00001", "SKU-A", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );
        saveMovement(
            "MVNT-00002", "SKU-B", StockMovementType.STOCK_IN,
            7, BASE_TIME.plusDays(1)
        );
        saveMovement(
            "MVNT-00003", "SKU-A", StockMovementType.STOCK_OUT,
            2, BASE_TIME.plusDays(2)
        );

        List<String> result = stockMovementService
            .getProductMovementHistory("SKU-A")
            .stream()
            .map(StockMovement::getMovementId)
            .toList();

        assertEquals(List.of("MVNT-00001", "MVNT-00003"), result);
    }

    @Test
    void getProductMovementHistory_shouldSortByTimestampAscending() {
        saveMovement(
            "MVNT-00002", "SKU-A", StockMovementType.STOCK_OUT,
            2, BASE_TIME.plusDays(1)
        );
        saveMovement(
            "MVNT-00001", "SKU-A", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );

        List<String> result = stockMovementService
            .getProductMovementHistory("SKU-A")
            .stream()
            .map(StockMovement::getMovementId)
            .toList();

        assertEquals(List.of("MVNT-00001", "MVNT-00002"), result);
    }

    @Test
    void getProductMovementHistory_shouldReturnEmptyListWhenNoMovementsForSku() {
        saveMovement(
            "MVNT-00001", "SKU-A", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );

        assertTrue(
            stockMovementService.getProductMovementHistory("SKU-B").isEmpty()
        );
    }

    @Test
    void getMovementsByPastDays_shouldReturnMovementsWithinRange() {
        saveMovement(
            "RECENT", "SKU-1", StockMovementType.STOCK_IN,
            5, LocalDateTime.now().minusHours(1)
        );
        saveMovement(
            "OLD", "SKU-1", StockMovementType.STOCK_IN,
            5, LocalDateTime.now().minusDays(10)
        );

        List<StockMovement> result =
            stockMovementService.getMovementsByPastDays(7);

        assertEquals(
            Set.of("RECENT"),
            Set.copyOf(
                result.stream().map(StockMovement::getMovementId).toList()
            )
        );
    }

    @Test
    void getMovementsByPastDays_shouldExcludeMovementsOutsideRange() {
        saveMovement(
            "OLD", "SKU-1", StockMovementType.STOCK_IN,
            5, LocalDateTime.now().minusDays(10)
        );

        assertTrue(stockMovementService.getMovementsByPastDays(7).isEmpty());
    }

    @Test
    void getMovementsByPastDays_shouldReturnAllWhenRangeIsLarge() {
        saveMovement(
            "RECENT", "SKU-1", StockMovementType.STOCK_IN,
            5, LocalDateTime.now().minusHours(1)
        );
        saveMovement(
            "OLD", "SKU-1", StockMovementType.STOCK_IN,
            5, LocalDateTime.now().minusDays(10)
        );

        List<StockMovement> result =
            stockMovementService.getMovementsByPastDays(365);

        assertEquals(
            Set.of("RECENT", "OLD"),
            Set.copyOf(
                result.stream().map(StockMovement::getMovementId).toList()
            )
        );
    }

    @Test
    void getMovementsByPastDays_shouldReturnEmptyListWhenNoMovementsWithinRange() {
        assertTrue(stockMovementService.getMovementsByPastDays(7).isEmpty());
    }

    @Test
    void getMovementsByType_shouldReturnOnlyStockInMovements() {
        saveMovement(
            "IN", "SKU-1", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );
        saveMovement(
            "OUT", "SKU-1", StockMovementType.STOCK_OUT,
            3, BASE_TIME.plusDays(1)
        );

        List<StockMovement> result =
            stockMovementService.getMovementsByType(StockMovementType.STOCK_IN);

        assertEquals(
            Set.of("IN"),
            Set.copyOf(
                result.stream().map(StockMovement::getMovementId).toList()
            )
        );
    }

    @Test
    void getMovementsByType_shouldReturnOnlyStockOutMovements() {
        saveMovement(
            "IN", "SKU-1", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );
        saveMovement(
            "OUT", "SKU-1", StockMovementType.STOCK_OUT,
            3, BASE_TIME.plusDays(1)
        );

        List<StockMovement> result =
            stockMovementService.getMovementsByType(StockMovementType.STOCK_OUT);

        assertEquals(
            Set.of("OUT"),
            Set.copyOf(
                result.stream().map(StockMovement::getMovementId).toList()
            )
        );
    }

    @Test
    void getMovementsByType_shouldReturnEmptyListWhenNoMovementsMatchType() {
        saveMovement(
            "IN", "SKU-1", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );

        assertTrue(
            stockMovementService.getMovementsByType(StockMovementType.STOCK_OUT)
                .isEmpty()
        );
    }

    @Test
    void getMovementById_shouldReturnMovementWhenFound() {
        StockMovement saved = saveMovement(
            "MVNT-00001", "SKU-1", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );

        assertSame(
            saved,
            stockMovementService.getMovementById("MVNT-00001")
        );
    }

    @Test
    void getMovementById_shouldThrowStockMovementNotFoundExceptionWhenMissing() {
        assertThrows(
            StockMovementNotFoundException.class,
            () -> stockMovementService.getMovementById("MISSING")
        );
    }

    @Test
    void createMovement_shouldCreateMovementWithGeneratedId() {
        stockMovementService.createMovement(
            new CreateMovementDto("SKU-1", StockMovementType.STOCK_IN, 5)
        );

        assertEquals("MVNT-00001", onlyMovement().getMovementId());
    }

    @Test
    void createMovement_shouldSetMovementFields() {
        stockMovementService.createMovement(
            new CreateMovementDto("SKU-1", StockMovementType.STOCK_OUT, 3)
        );

        StockMovement movement = onlyMovement();

        assertEquals("SKU-1", movement.getProductSku());
        assertEquals(StockMovementType.STOCK_OUT, movement.getType());
        assertEquals(3, movement.getQuantity());
        assertNotNull(movement.getTimestamp());
        assertNull(movement.getRemarks());
    }

    @Test
    void createMovement_shouldPersistMovementInRepository() {
        stockMovementService.createMovement(
            new CreateMovementDto("SKU-1", StockMovementType.STOCK_IN, 5)
        );

        assertTrue(
            movementRepository.findMovementById("MVNT-00001").isPresent()
        );
    }

    @Test
    void createMovement_shouldGenerateSequentialIds() {
        stockMovementService.createMovement(
            new CreateMovementDto("SKU-1", StockMovementType.STOCK_IN, 5)
        );
        stockMovementService.createMovement(
            new CreateMovementDto("SKU-1", StockMovementType.STOCK_OUT, 2)
        );

        Set<String> ids = Set.copyOf(
            movementRepository.getAllMovements()
                .stream()
                .map(StockMovement::getMovementId)
                .toList()
        );

        assertEquals(Set.of("MVNT-00001", "MVNT-00002"), ids);
    }

    @Test
    void createMovement_shouldGenerateIdBasedOnCurrentCount() {
        saveMovement(
            "EXISTING", "SKU-1", StockMovementType.STOCK_IN,
            5, BASE_TIME
        );

        stockMovementService.createMovement(
            new CreateMovementDto("SKU-1", StockMovementType.STOCK_OUT, 2)
        );

        assertTrue(
            movementRepository.findMovementById("MVNT-00002").isPresent()
        );
    }

    @Test
    void createMovement_shouldGenerateDistinctIdsForMultipleMovements() {
        stockMovementService.createMovement(
            new CreateMovementDto("SKU-1", StockMovementType.STOCK_IN, 5)
        );
        stockMovementService.createMovement(
            new CreateMovementDto("SKU-1", StockMovementType.STOCK_OUT, 2)
        );
        stockMovementService.createMovement(
            new CreateMovementDto("SKU-2", StockMovementType.STOCK_IN, 7)
        );

        Set<String> ids = Set.copyOf(
            movementRepository.getAllMovements()
                .stream()
                .map(StockMovement::getMovementId)
                .toList()
        );

        assertEquals(3, ids.size());
    }

    private StockMovement saveMovement(
        String movementId,
        String productSku,
        StockMovementType type,
        int quantity,
        LocalDateTime timestamp
    ) {
        StockMovement movement = new StockMovement(
            movementId,
            productSku,
            type,
            quantity,
            timestamp,
            null
        );
        movementRepository.save(movement);
        return movement;
    }

    private StockMovement onlyMovement() {
        List<StockMovement> movements = movementRepository.getAllMovements();
        assertEquals(1, movements.size());
        return movements.get(0);
    }
}
