package com.ighorosipov.core_testing.fake.ringtone

import com.ighorosipov.domain.ringtone.model.Ringtone
import com.ighorosipov.domain.ringtone.repository.RingtoneRepository

class FakeRingtoneRepository : RingtoneRepository {
    var ringtones = listOf<Ringtone>()

    override suspend fun getRingtones(): List<Ringtone> = ringtones

    override suspend fun findTitleByUri(uri: String?): String? {
        return ringtones.find { it.uri == uri }?.title
    }
}