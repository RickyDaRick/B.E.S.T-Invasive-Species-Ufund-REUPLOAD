package com.ufund.api.ufundapi.repository;

import java.io.File;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;

import com.ufund.api.ufundapi.entity.Need;
import tools.jackson.databind.ObjectMapper;

/**
 * The {@code UfundFileRepository} class reads and writes {@code needs.json}
 * <p>
 * This class provides methods for creating, updating, getting, and deleting a need object
 * by reading and writing the DAO.
 * </p>
 *
 * @author SWEN-261 Group 5e
 * @version 1.1
 * @since 1.0
 */
public class UfundFileRepository implements UfundRepository {
    
    Map<Long, Need> needs;
    private ObjectMapper objectMapper;
    private static int nextId = 0;
    private String filename;

    /**
     * Constructor of a {@code UfundFileRepository}
     * Loads a need from the DAO file.
     * 
     * @param filename The name of the DAO file.
     * @param objectMapper The map of the id paired with the {@link Need}
     * @return The need that was created and the HTTP Response code.
     */
    public UfundFileRepository(
    @Value("${needs.file}") String filename,
    ObjectMapper objectMapper){
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /**
     * Writes the DAO file by updating or creating the {@link Need}
     */
    private void save() {
        objectMapper.writeValue(new File(filename), needs.values());
    }
    /**
     * Returns the next id available to be assigned to a {@link Need}.
     * @return The next id available.
     */
    private synchronized static int nextId() {
        return nextId++;
    }
    /**
     * Gets the {@code objectMapper} from the DAO file
     * Reads the DAO file to populate from the {@code objectMapper} in order
     * to return an array of all the needs.
     * @return The need array.
     */
    private Need[] getNeedsArray(){
        File file = new File(filename);
        if (!file.exists()) {
            return new Need[0];
        }
        return objectMapper.readValue(file, Need[].class);
    }
    /**
     * Loads the {@code objectMapper} from the DAO file
     * Reads the DAO file to populate the {@code objectMapper}
     * @return Returns {@code true} if no errors occured on load.
     * @exception e Error that occured when loading from the DAO file.
     */
    private boolean load(){
        try{
            needs = new TreeMap<>();
            nextId = 0;
            Need[] needsArray = getNeedsArray();
            for (Need need : needsArray) {
                needs.put(need.getId(), need);
                if (need.getId() >= nextId) {
                    nextId = need.getId().intValue() + 1;
                }
            }
            return true;
        }catch (Exception e){
            return false;
        }
    }
    
    /**
     * Creates a new need object
     * Creates and writes a new need into the DAO File
     * @param need The {@link Need} object to be created.
     * @return The need that was written in the DAO File.
     */
    @Override
    public Optional<Need> create(Need need){
        synchronized (needs) {
            for(Need needle : needs.values()){
                if(needle.getName().equalsIgnoreCase(need.getName())){
                    return Optional.empty();
                }
            }
            try {
                need.setId((long) nextId());
                needs.put(need.getId(), need);
                save();
                return Optional.of(need);
            } catch (Exception e) {
                needs.remove(need.getId());
                return Optional.empty();
            }
        }
    }
    /**
     * Updates a need object in the DAO file
     * Finds a need object in the DAO file and 
     * replaces it with a replacement need.
     * @param id The id of the need to be updated.
     * @param need The {@link Need} object to be updated.
     * @return The need that was written in the DAO File.
     */
    @Override
    public Optional<Need> update(long id, Need need){
        synchronized (needs) {
            for(Need needle : needs.values()){
                if (!Objects.equals(needle.getId(), id)
                    && needle.getName().equalsIgnoreCase(need.getName())) {
                    return Optional.empty();
                }
            }
            if (!needs.containsKey(id)) {
                return Optional.empty();
            }
            need.setId(id);          
            needs.put(id, need);
            save();
            return Optional.of(need);
        }
    }

    /**
     * Deletes a need object in the DAO file
     * Finds a need object and removes it in the DAO file.
     * @param id The id of the need to be deleted.
     * @return If the need was removed from the DAO File.
     */
    @Override
    public boolean delete(long id){
        synchronized (needs) {
            if (needs.containsKey(id)) {
                try{
                    needs.remove(id);
                    save();
                    return true;
                } catch(Exception e) {
                    return false;
                }
            }
        }
        return false;
    }

    /**
     * Searches the DAO file for a need that matches the search string.
     * Creates a list of needs that checks if the 
     * name of it matches or contains the search keyword.
     * @param search The keyword to filter the list of needs.
     * @return Returns the list of filtered needs.
     */
    @Override
    public List<Need> search(String search){
        synchronized (needs) {
            try{
                List<Need> result = new ArrayList<>();
                if(search == null || search.isBlank()){
                    return result;
                }
                String text = search.trim().toLowerCase();
                for(Need need : needs.values()){
                    String name = need.getName();
                    if(!need.isInvalid() && name.toLowerCase().contains(text)){
                        result.add(need);
                    }
                }
                return result;
            } catch (Exception e) {
                return Collections.emptyList();
            }
        }
    }

    /**
     * Gets a need object in the DAO file
     * @param id The id of the need to be fetched.
     * @return Returns the need or {@code Optional.empty()}.
     */
    @Override
    public Optional<Need> get(long id) {
        synchronized (needs) {
            if (needs.containsKey(id)) {
                return Optional.of(needs.get(id));
            }
        }
        return Optional.empty();
    }

    /**
     * Gets the list of all the needs object in the DAO file.
     * @return Returns the list of needs or {@code null} if empty.
     */
    @Override
    public List<Need> getAll(){
        synchronized (needs) {
            try {
                return new ArrayList<>(needs.values());
            } catch (Exception e) {
                return null;
            }
        }
    }
}
