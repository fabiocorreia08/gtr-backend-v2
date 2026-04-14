package br.gov.cmb.gtr.service;

import org.springframework.stereotype.Service;

@Service
public class LogonHoursGeneratorService {

    public byte[] gerarJanela(int startHour, int endHour) {

        byte[] arr = new byte[21];

        for (int day = 0; day < 7; day++) {
            for (int hour = startHour; hour < endHour; hour++) {

                int index = (day * 24) + hour;
                int byteIndex = index / 8;
                int bitIndex = index % 8;

                arr[byteIndex] |= (byte) (1 << bitIndex);
            }
        }

        return arr;
    }
}
