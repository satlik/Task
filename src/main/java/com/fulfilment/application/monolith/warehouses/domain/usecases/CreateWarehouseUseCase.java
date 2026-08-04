package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
      this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    // Business Unit must be unique
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new IllegalArgumentException("Business Unit Code already exists");
    }

    // Location must exist
    Location location = locationResolver.resolveByIdentifier(warehouse.location);

    if (location == null) {
      throw new IllegalArgumentException("Invalid location");
    }

    // Active warehouses in this location
    List<Warehouse> warehouses =
            warehouseStore.getAll().stream()
                    .filter(w -> w.archivedAt == null)
                    .filter(w -> w.location.equals(location.identification))
                    .toList();

    // Maximum number of warehouses
    if (warehouses.size() >= location.maxNumberOfWarehouses) {
      throw new IllegalArgumentException(
              "Maximum number of warehouses reached");
    }

    // Total capacity at location
    int currentCapacity =
            warehouses.stream()
                    .mapToInt(w -> w.capacity)
                    .sum();

    if (currentCapacity + warehouse.capacity > location.maxCapacity) {
      throw new IllegalArgumentException(
              "Location capacity exceeded");
    }

    // Warehouse stock cannot exceed its capacity
    if (warehouse.stock > warehouse.capacity) {
      throw new IllegalArgumentException(
              "Warehouse stock exceeds capacity");
    }

    warehouseStore.create(warehouse);
  }
}
