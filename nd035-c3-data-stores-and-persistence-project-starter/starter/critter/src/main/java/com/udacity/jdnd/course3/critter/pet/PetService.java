package com.udacity.jdnd.course3.critter.pet;

import com.udacity.jdnd.course3.critter.user.Customer;
import com.udacity.jdnd.course3.critter.user.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PetService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public Pet savePet(Pet pet, long ownerId) {
        Customer owner = customerRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("No customer exists with id=" + ownerId));

        pet.setOwner(owner);
        Pet savedPet = petRepository.save(pet);

        // Ensure the bidirectional association is maintained
        List<Pet> ownedPets = owner.getPets();
        if (ownedPets == null) {
            ownedPets = new java.util.ArrayList<>();
            owner.setPets(ownedPets);
        }
        ownedPets.add(savedPet);
        customerRepository.save(owner);

        return savedPet;
    }

    public Pet getPetById(long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No pet exists with id=" + id));
    }

    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    public List<Pet> getPetsByOwner(long ownerId) {
        Customer owner = customerRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("No customer exists with id=" + ownerId));
        return petRepository.findByOwner(owner);
    }
}
