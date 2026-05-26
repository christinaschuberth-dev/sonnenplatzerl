import { defineStore } from 'pinia';
import axios from 'axios';
import {useNotificationStore} from "@/stores/notificationStore.js";

const SERVER = 'https://api.open-meteo.com/v1/forecast?latitude=48.2084&longitude=16.3731&hourly=cloud_cover&current=is_day,cloud_cover&timezone=auto';

export const useWeatherStore = defineStore ('weather', {
    state: () =>({
        cloudcover: null,
        isDay: null    //1=true, 0=false
    }),
    getters: {
        sunStatus(){
            if(this.cloudcover){
                if(this.cloudcover > 80) return 'cloudy';
            }
            if(/*shadeMap sagt Schatten. Jetzt zum testen:*/true) return 'shade';
            return 'sunny';
        }
    },
    actions: {
        async getWeather() {
            const notificationStore = useNotificationStore();
            try {
                const response = await axios.get(SERVER);
                this.cloudcover = response.data.current.cloud_cover;
                this.isDay = response.data.current.is_day; //TODO: verbinden mit MapView für Nachtmodus auf der Karte
                //console.log('cloudcover' + this.cloudcover);
                //console.log('isDay' + this.isDay);
            } catch {
                notificationStore.showMessage('Das aktuelle Wetter konnte nicht geladen werden.', 'error')
            }
        }
    }
    });