package com.smartcampus.resources;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Sensor;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

/**
 * Resource class for managing Sensors.
 * Base Path: /sensors
 */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    // Singleton DataStore instance (acts as in-memory database)
    private DataStore store = DataStore.getInstance();

    /**
     * GET method to retrieve all sensors.
     * Optional query parameter ?type= to filter sensors by type.
     * Example: /sensors?type=temperature
     */
    @GET
    public Response getSensors(@QueryParam("type") String type) {

        // Get all sensors from the datastore
        List<Sensor> result = new ArrayList<>(store.sensors.values());

        // If type parameter is provided, filter sensors by type
        if (type != null) {
            result.removeIf(s ->
                !s.getType().equalsIgnoreCase(type));
        }

        // Return 200 OK with sensor list
        return Response.ok(result).build();
    }

    /**
     * POST method to create a new sensor.
     * URL: /sensors
     */
    @POST
    public Response createSensor(Sensor sensor) {

        // Check if the room linked to this sensor exists
        if (!store.rooms.containsKey(sensor.getRoomId())) {
            // If room does not exist, throw custom exception
            throw new LinkedResourceNotFoundException(sensor.getRoomId());
        }

        // Add sensor to sensor map
        store.sensors.put(sensor.getId(), sensor);

        // Add sensor ID to the corresponding room's sensor list
        store.rooms.get(sensor.getRoomId())
            .getSensorIds().add(sensor.getId());

        // Initialize an empty readings list for this sensor
        store.readings.put(sensor.getId(), new ArrayList<>());

        // Return 201 Created with created sensor
        return Response.status(201).entity(sensor).build();
    }

    /**
     * Sub-resource locator for sensor readings.
     * URL: /sensors/{sensorId}/readings
     * Delegates request handling to SensorReadingResource class.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadings(
            @PathParam("sensorId") String sensorId) {

        // Pass sensorId to SensorReadingResource
        return new SensorReadingResource(sensorId);
    }
}