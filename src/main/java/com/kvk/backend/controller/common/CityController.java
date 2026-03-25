package com.kvk.backend.controller.common;

import com.kvk.backend.dto.CityDto;
import com.kvk.backend.model.project.City;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController("commonCityController")
@RequestMapping("/api/common/cities")
public class CityController {

    private static final Map<City, String> CITY_LABELS = Map.ofEntries(
            Map.entry(City.ALMATY,      "Алматы"),
            Map.entry(City.ASTANA,      "Астана"),
            Map.entry(City.SHYMKENT,    "Шымкент"),
            Map.entry(City.KARAGANDA,   "Караганда"),
            Map.entry(City.AKTOBE,      "Актобе"),
            Map.entry(City.TARAZ,       "Тараз"),
            Map.entry(City.PAVLODAR,    "Павлодар"),
            Map.entry(City.OSKEMEN,     "Усть-Каменогорск"),
            Map.entry(City.SEMEY,       "Семей"),
            Map.entry(City.ATYRAU,      "Атырау"),
            Map.entry(City.KYZYLORDA,   "Кызылорда"),
            Map.entry(City.KOSTANAY,    "Костанай"),
            Map.entry(City.ORAL,        "Уральск"),
            Map.entry(City.PETROPAVL,   "Петропавловск"),
            Map.entry(City.AKTAU,       "Актау"),
            Map.entry(City.TEMIRTAU,    "Темиртау"),
            Map.entry(City.TURKISTAN,   "Туркестан"),
            Map.entry(City.KOKSHETAU,   "Кокшетау"),
            Map.entry(City.TALDYKORGAN, "Талдыкорган"),
            Map.entry(City.EKIBASTUZ,   "Экибастуз"),
            Map.entry(City.RUDNIY,      "Рудный")
    );

    @GetMapping
    public ResponseEntity<List<CityDto>> getCities() {
        List<CityDto> cities = Arrays.stream(City.values())
                .map(city -> new CityDto(city.name(), CITY_LABELS.getOrDefault(city, city.name())))
                .collect(Collectors.toList());
        return ResponseEntity.ok(cities);
    }
}
