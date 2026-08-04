package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Instant;
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(
          WarehouseStore warehouseStore,
          LocationResolver locationResolver) {

    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    // TODO implement this method
    Warehouse previous =
            warehouseStore.findByBusinessUnitCode(
                    newWarehouse.businessUnitCode);


    if (previous == null)
      throw new IllegalArgumentException("Warehouse not found");

    Location location =
            locationResolver.resolveByIdentifier(newWarehouse.location);

    if (location == null)
      throw new IllegalArgumentException("Invalid location");

    if (newWarehouse.capacity < previous.stock)
      throw new IllegalArgumentException("Capacity too small");

    if (newWarehouse.stock != previous.stock)
      throw new IllegalArgumentException("Stock mismatch");

    previous.archivedAt = LocalDateTime.from(Instant.now());

    warehouseStore.update(previous);

    warehouseStore.create(newWarehouse);
  }

}
