package com.udacity.jdnd.course3.critter.pet;

import com.udacity.jdnd.course3.critter.user.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/pet")
public class PetController {

    @Autowired
    private PetService petService;

    @PostMapping
    public PetDTO savePet(@RequestBody PetDTO petDataTransferObject) {
        Pet petToPersist = toPetEntity(petDataTransferObject);
        Pet persistedPet = petService.savePet(petToPersist, petDataTransferObject.getOwnerId());
        return toPetDto(persistedPet);
    }

    @GetMapping("/{petId}")
    public PetDTO getPet(@PathVariable long petId) {
        Pet foundPet = petService.getPetById(petId);
        return toPetDto(foundPet);
    }

    @GetMapping("/owner/{ownerId}")
    public List<PetDTO> getPetsByOwner(@PathVariable long ownerId) {
        List<Pet> ownerPets = petService.getPetsByOwner(ownerId);
        return toPetDtoList(ownerPets);
    }

    @GetMapping
    public List<PetDTO> getPets() {
        List<Pet> allPets = petService.getAllPets();
        return toPetDtoList(allPets);
    }

    /**
     * Map a {@link Pet} entity into the external {@link PetDTO} representation.
     */
    private PetDTO toPetDto(Pet petEntity) {
        PetDTO dto = new PetDTO();
        dto.setId(petEntity.getId());
        dto.setName(petEntity.getName());
        dto.setType(petEntity.getType());
        dto.setBirthDate(petEntity.getBirthDate());
        dto.setNotes(petEntity.getNotes());

        Customer owner = petEntity.getOwner();
        if (owner != null) {
            dto.setOwnerId(owner.getId());
        }

        return dto;
    }

    /**
     * Convert a collection of {@link Pet} entities to DTOs using an explicit loop.
     */
    private List<PetDTO> toPetDtoList(List<Pet> petEntities) {
        List<PetDTO> dtos = new ArrayList<>();
        for (Pet pet : petEntities) {
            dtos.add(toPetDto(pet));
        }
        return dtos;
    }

    /**
     * Build a {@link Pet} entity from the incoming DTO payload.
     */
    private Pet toPetEntity(PetDTO petDataTransferObject) {
        Pet pet = new Pet();
        pet.setName(petDataTransferObject.getName());
        pet.setType(petDataTransferObject.getType());
        pet.setBirthDate(petDataTransferObject.getBirthDate());
        pet.setNotes(petDataTransferObject.getNotes());
        return pet;
    }
}
