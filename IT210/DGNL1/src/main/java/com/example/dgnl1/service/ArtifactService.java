package com.example.dgnl1.service;

import com.example.dgnl1.entity.Artifact;
import com.example.dgnl1.repository.ArtifactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtifactService {
    private final ArtifactRepository repository;
    public List<Artifact> getAllArtifacts() {
        return repository.findAll();
    }

    public Artifact save(Artifact artifact) {
        return repository.save(artifact);
    }

    public Artifact findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
