package org.raflab.avantureservice.service;

import org.raflab.avantureservice.converter.AdventureCategoriesConverter;
import org.raflab.avantureservice.converter.AdventureReviewsConverter;
import org.raflab.avantureservice.converter.AdventuresConverter;
import org.raflab.avantureservice.dto.request.AdventureCategoriesRequest;
import org.raflab.avantureservice.dto.request.AdventureReviewsRequest;
import org.raflab.avantureservice.dto.response.AdventureCategoriesResponse;
import org.raflab.avantureservice.dto.response.AdventureReviewResponse;
import org.raflab.avantureservice.model.AdventureReviews;
import org.raflab.avantureservice.model.Adventures;
import org.raflab.avantureservice.repositories.AdventureCategoriesRepository;
import org.raflab.avantureservice.repositories.AdventureReviewsRepository;
import org.raflab.avantureservice.repositories.AdventuresRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdventureReviewsService {
    @Autowired
    private AdventureReviewsRepository adventureReviewsRepository;
    @Autowired
    private AdventuresRepository adventuresRepository;
    public void save(AdventureReviewsRequest adventureReviewsRequest) {
        AdventureReviews adventureReviews = AdventureReviewsConverter.toAdventureReviews(adventureReviewsRequest);
        Optional<Adventures> adventures=adventuresRepository.findByTitle(adventureReviewsRequest.getAdventuresRequest().getTitle());

        if(adventures.isPresent()){
            adventureReviews.setAdventures(adventures.get());
        }else {
            Adventures newAdventures= AdventuresConverter.toAdventures(adventureReviewsRequest.getAdventuresRequest());
            adventuresRepository.save(newAdventures);
            adventureReviews.setAdventures(newAdventures);
        }

        adventureReviewsRepository.save(adventureReviews);
    }
    public List<AdventureReviewResponse> getAllAdventureReviews() {
        return AdventureReviewsConverter.toAdventureReviewsResponseList(adventureReviewsRepository.findAll());
    }

    public AdventureReviewResponse findbyid(Long id){
        return AdventureReviewsConverter.toAdventuresReviewsResponse(adventureReviewsRepository.findById(id).get());
    }

    public void updateById(AdventureReviewsRequest adventureReviewsRequest,Long id){

        if(adventureReviewsRepository.existsById(id)){
            AdventureReviews adventureReviews=adventureReviewsRepository.findById(id).get();
            adventureReviews.setComment(adventureReviewsRequest.getComment());
            adventureReviews.setRating(adventureReviewsRequest.getRating());
            adventureReviews.setCreated_at(adventureReviewsRequest.getCreated_at());
            adventureReviews.setAdventures(AdventuresConverter.toAdventures(adventureReviewsRequest.getAdventuresRequest()));
            adventureReviewsRepository.save(adventureReviews);
        }else {
            adventureReviewsRepository.save(AdventureReviewsConverter.toAdventureReviews(adventureReviewsRequest));
        }
    }

    public void deleteById(Long id){
        adventureReviewsRepository.deleteById(id);
    }
}
