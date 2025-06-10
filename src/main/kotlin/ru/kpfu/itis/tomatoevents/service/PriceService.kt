package ru.kpfu.itis.tomatoevents.service

import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.kpfu.itis.tomatoevents.entity.Price
import ru.kpfu.itis.tomatoevents.repository.PriceRepository


@Service
@Transactional(readOnly = true)
class PriceService(
    private val priceRepository: PriceRepository
) {
    fun findAllByIds(ids:List<Long>):List<Price> {
        return ids.mapNotNull { id -> priceRepository.findByIdOrNull(id) }
    }


    @Transactional
    fun save(price:Price){
        priceRepository.save(price)
    }

}