package com.adela.warehouse.truck;

import com.adela.warehouse.mapper.TruckMapper;
import com.adela.warehouse.truck.dto.TruckRequest;
import com.adela.warehouse.truck.dto.TruckResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

@Service
public class TruckService {

    private static final Logger LOGGER = LogManager.getLogger(TruckService.class);

    private final TruckRepository truckRepository;
    private final TruckMapper mapper;

    public TruckService(TruckRepository truckRepository, TruckMapper mapper) {
        this.truckRepository = truckRepository;
        this.mapper = mapper;
    }

    public TruckResponse createTruck(TruckRequest request){
        Truck truckToCreate = mapper.truckRequestToTruck(request);
        truckRepository.save(truckToCreate);
        LOGGER.info("Truck created successfully: {}", truckToCreate);
        TruckResponse response = mapper.truckToTruckResponse(truckToCreate);
        return response;
    }

    public TruckResponse updateTruck(Long truckId, TruckRequest request){
        Truck truckToUpdate = truckRepository.findById(truckId)
                .orElseThrow(()-> new IllegalStateException("Truck with id: "+ truckId + " is not found."));
        mapper.updateTruckFromRequest(request, truckToUpdate);
        truckRepository.save(truckToUpdate);
        LOGGER.info("Truck updated successfully {}", truckToUpdate);
        return mapper.truckToTruckResponse(truckToUpdate);
    }

    public void deleteTruckById(Long truckId){
        boolean truckExists = truckRepository.existsById(truckId);
        if (!truckExists){
            LOGGER.warn("Truck with id {} not found", truckId);
            throw new IllegalStateException("Truck with id: "+ truckId + " is not found.");
        }
        truckRepository.deleteById(truckId);
        LOGGER.info("Truck with id {} deleted successfully", truckId);
    }

    public TruckResponse findTruckById(Long truckId){
        Truck truck = truckRepository.findById(truckId)
                .orElseThrow(()-> new IllegalStateException("Truck with id: "+ truckId + " is not found."));
        return mapper.truckToTruckResponse(truck);
    }


}
