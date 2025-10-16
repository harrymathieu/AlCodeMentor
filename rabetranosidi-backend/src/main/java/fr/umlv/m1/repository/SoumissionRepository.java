package fr.umlv.m1.repository;


import fr.umlv.m1.model.Soumission;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped public class SoumissionRepository implements PanacheRepository<Soumission> {}

