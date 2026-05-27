import { defineStore } from 'pinia';
import axios from 'axios';
import {useNotificationStore} from "@/stores/notificationStore.js";

const SERVER = 'https://api.open-meteo.com/v1/forecast?latitude=48.2084&longitude=16.3731&hourly=cloud_cover&current=is_day,cloud_cover&timezone=auto';

export const useWeatherStore = defineStore ('weather', {
    state: () =>({
        cloudcover: null,
        isDay: null    //1=true, 0=false
    }),
    actions: {
        async getWeather() {
            const notificationStore = useNotificationStore();
            try {
                const response = await axios.get(SERVER);
                this.cloudcover = response.data.current.cloud_cover;
                this.isDay = response.data.current.is_day;

                if (this.cloudcover > 90) {
                    notificationStore.showMessage("Das Wetter ist bewölkt. Aktuell gibt's kein Platzerl in der Sonne.", "info");
                }
            } catch {
                notificationStore.showMessage('Das aktuelle Wetter konnte nicht geladen werden.', 'error');
            }
        }
    }
});