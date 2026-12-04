package repository.impl;

import repository.Repository;

import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public abstract class AbstractFileRepository<T,ID> implements Repository<T,ID> {
    private final Path file;
    private final Map<ID, T> storage = new LinkedHashMap<>();

    protected AbstractFileRepository(Path file) {
        this.file = file;
        load();

    }
    protected abstract ID getId(T entity);

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void save(T entity) {
    storage.put(getId(entity), entity);
    persist();
    }

    @Override
    public void deleteById(ID id) {
    storage.remove(id);
    persist();
    }

    @SuppressWarnings("Unchecked")
    private void load() {
        if (!Files.exists(file)){
            return;
        }
        try(ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))){
            Map<ID, T> loaded = (Map<ID, T>) in.readObject();
            storage.clear();
            storage.putAll(loaded);
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Could not load data file: " + file ,e);

        }
    }
    private void persist(){
        try {
            if (file.getParent() != null){
                Files.createDirectories(file.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))){
                out.writeObject(storage);
            }
        }catch (IOException e){
            throw new IllegalStateException("Could not save the file: " + file, e);
        }
    }
}
