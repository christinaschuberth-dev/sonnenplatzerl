import {defineStore} from "pinia";

export const useShadeMapStore = defineStore('shadeMap', {
    state: () => ({
        currentDate: new Date()  // aktuelles Datum + Uhrzeit als Default
    }),
    actions: {
        setDate(year, month, day) {
            const date = new Date(this.currentDate);
            date.setFullYear(year);
            date.setMonth(month);
            date.setDate(day);
            this.currentDate = date;
        },
        setTime(hours, minutes) {
            const date = new Date(this.currentDate);
            date.setHours(hours);
            date.setMinutes(minutes);
            this.currentDate = date;
        }
    }
});