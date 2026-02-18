/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Controller for retrieving health records and visits for pets.
 */
@Controller
class HealthRecordController {

	private final OwnerRepository owners;

	HealthRecordController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GetMapping("/owners/{ownerId}/pets/{petId}/health-record")
	public @ResponseBody HealthRecord showHealthRecord(@PathVariable("ownerId") int ownerId,
			@PathVariable("petId") int petId) {
		Pet pet = findPet(ownerId, petId);
		return pet.getHealthRecord();
	}

	@GetMapping("/owners/{ownerId}/pets/{petId}/health-record/visits")
	public @ResponseBody HealthVisits showHealthVisits(@PathVariable("ownerId") int ownerId,
			@PathVariable("petId") int petId) {
		HealthVisits healthVisits = new HealthVisits();
		healthVisits.getVisitList().addAll(showHealthRecord(ownerId, petId).getVisits());
		return healthVisits;
	}

	private Pet findPet(int ownerId, int petId) {
		Optional<Owner> optionalOwner = this.owners.findById(ownerId);
		Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
				"Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));

		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException("Pet with id " + petId + " not found for owner with id " + ownerId + ".");
		}
		return pet;
	}

}