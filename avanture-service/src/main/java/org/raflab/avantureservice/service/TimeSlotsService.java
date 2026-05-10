package org.raflab.avantureservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.raflab.avantureservice.client.VodiciClient;
import org.raflab.avantureservice.converter.AdventuresConverter;
import org.raflab.avantureservice.converter.TimeSlotsConverter;
import org.raflab.avantureservice.dto.request.TimeSlotsRequest;
import org.raflab.avantureservice.dto.response.GuideResponse;
import org.raflab.avantureservice.dto.response.TimeSlotsResponse;
import org.raflab.avantureservice.dto.response.VacationsResponse;
import org.raflab.avantureservice.model.Adventures;
import org.raflab.avantureservice.model.TimeSlots;
import org.raflab.avantureservice.observer.AnnouncementsSubscriber;
import org.raflab.avantureservice.observer.TimeSlotPublisher;
import org.raflab.avantureservice.repositories.AdventuresRepository;
import org.raflab.avantureservice.repositories.TimeSlotsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TimeSlotsService implements TimeSlotPublisher {
    @Autowired
    private TimeSlotsRepository timeSlotsRepository;
    @Autowired
    private AdventuresRepository adventuresRepository;

    private final List<AnnouncementsSubscriber> subscribers = new ArrayList<>();

    private final VodiciClient vodiciClient;

    public TimeSlotsService(VodiciClient vodiciClient, List<AnnouncementsSubscriber> subscriber) {
        this.vodiciClient = vodiciClient;
        this.subscribers.addAll(subscriber);
    }

    @CircuitBreaker(name = "vodiciServiceCB", fallbackMethod = "fallBackCreateTimeSlot")
    @RateLimiter(name = "vodiciServiceRateLimit", fallbackMethod = "fallBackRateLimitTimeSlot")
    @Retry(name = "vodiciServiceCB")
    public void save(TimeSlotsRequest timeSlotsRequest) {
        TimeSlots timeSlots=TimeSlotsConverter.toTimeSlots(timeSlotsRequest);
        Optional<Adventures> adventures=adventuresRepository.findByTitle(timeSlotsRequest.getAdventuresRequest().getTitle());

        GuideResponse guideResponse=vodiciClient.getGuideById(timeSlotsRequest.getAdventuresRequest().getGuide_id());
        List<VacationsResponse> vacationsList=vodiciClient.getVacationsByImeAndPrezime(guideResponse.getFirst_name(),guideResponse.getLast_name());

        for(VacationsResponse vacationsResponse:vacationsList){
            if(timeSlots.getStartTime().isBefore(vacationsResponse.getEndDate()) && timeSlots.getEndTime().isAfter(vacationsResponse.getStartDate())){
                return;
            }
        }

        if(adventures.isPresent()){
            timeSlots.setAdventures(adventures.get());
        }else {
            Adventures newAdventures= AdventuresConverter.toAdventures(timeSlotsRequest.getAdventuresRequest());
            newAdventures.setGuide_id(timeSlotsRequest.getAdventuresRequest().getGuide_id());
            adventuresRepository.save(newAdventures);
            timeSlots.setAdventures(newAdventures);
        }
        timeSlotsRepository.save(timeSlots);

        notifySubscriber(timeSlots);


    }
    public List<TimeSlotsResponse> getAllTimeSlots() {
        return TimeSlotsConverter.toTimeSlotsResponseList(timeSlotsRepository.findAll());
    }

    public void updateById(TimeSlotsRequest timeSlotsRequest, Long id){

        if(timeSlotsRepository.existsById(id)){
            TimeSlots timeSlots=timeSlotsRepository.findById(id).get();
            timeSlots.setStartTime(timeSlotsRequest.getStartTime());
            timeSlots.setEndTime(timeSlotsRequest.getEndTime());
            timeSlots.setCurrent_occupancy(timeSlotsRequest.getCurrent_occupancy());
            timeSlots.setMax_capacity(timeSlotsRequest.getMax_capacity());
            timeSlots.setAdventures(AdventuresConverter.toAdventures(timeSlotsRequest.getAdventuresRequest()));
            timeSlotsRepository.save(timeSlots);
        }else {
            timeSlotsRepository.save(TimeSlotsConverter.toTimeSlots(timeSlotsRequest));
        }
    }

    public TimeSlotsResponse findbyid(Long id){
        return TimeSlotsConverter.toTimeSlotResponse(timeSlotsRepository.findById(id).get());
    }

    public void deleteById(Long id){
        timeSlotsRepository.deleteById(id);
    }
    public void fallBackCreateTimeSlot(TimeSlotsRequest timeSlotsRequest, Throwable t) {
        if (t instanceof feign.FeignException.NotFound) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Nemoguće proveriti dostupnost: Vodič sa ID-jem " +
                            timeSlotsRequest.getAdventuresRequest().getGuide_id() +
                            " nije pronađen ili ne postoje podaci o njegovim odmorima."
            );
        }

        if (t instanceof org.springframework.web.server.ResponseStatusException) {
            throw (org.springframework.web.server.ResponseStatusException) t;
        }

        throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                "Sistemi za proveru vodiča i odmora su trenutno nedostupni. Termin ne može biti rezervisan."
        );
    }

    public void fallBackRateLimitTimeSlot(TimeSlotsRequest timeSlotsRequest, Throwable t) {
        throw new ResponseStatusException(
                HttpStatus.TOO_MANY_REQUESTS,
                "Previse zahteva prema sistemu vodica. Pokusajte ponovo malo kasnije."
        );
    }

    @Override
    public void addSubscriber(AnnouncementsSubscriber subscriber) {
        if (subscriber != null && !subscribers.contains(subscriber)) {
            subscribers.add(subscriber);
        }
    }

    @Override
    public void removeSubscriber(AnnouncementsSubscriber subscriber) {
        subscribers.remove(subscriber);
    }

    @Override
    public void notifySubscriber(TimeSlots timeSlots) {
        for(AnnouncementsSubscriber subscriber : subscribers){
            subscriber.update(timeSlots);
        }
    }

}
