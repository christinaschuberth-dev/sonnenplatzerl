<script setup>
  import GoogleMapsButton from "@/components/GoogleMapsButton.vue";
  import SunStatusIcon from "@/components/SunStatusIcon.vue";
  import {useWeatherStore} from "@/stores/weatherStore.js";
  import AddOutsideAreaButton from "@/components/AddOutsideAreaButton.vue";

  const weatherStore = useWeatherStore()

  //TestLokal TODO: löschen
  const locale = {
    name: 'Café Hawelka',
    streetname: 'Dorotheergasse 6',
    postcode: '1010',
    city: 'Wien',
    cuisine: 'Österreichisch',
    wheelchair: true,
    outdoorSeating: true,
    email: 'office@hawelka.at',
    websiteLink: 'https://hawelka.at',
    lat: '48.2087250100687',
    lon: '16.369876827647925'
  }

</script>

<template>
  <div class="card" style="width: 18rem;">
    <div class="card-body">
      <h5 :class="card-title">{{ locale.name }}</h5>
      <h6 class="card-subtitle mb-2 text-body-secondary locale-data">
        {{ locale.streetname }}
        ,
        {{ locale.postcode }}
        {{ locale.city }}
      </h6>
      <div class="locale-data-box">
        <ul>
          <li v-if="locale.outdoorSeating">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#FF6D00">
              <path d="M500-120v-440q-14-18-34.5-29T420-600q-25 0-45.5 10.5T340-560h-80q0-117 81.5-198.5T540-840q117 0 198.5 81.5T820-560h-80q-14-19-34.5-29.5T660-600q-25 0-45.5 11T580-560v440h-80Zm33-520h14q23-19 52.5-29.5T661-680q11 0 21.5 1.5T704-675q-27-39-70-62t-94-23q-51 0-94 23t-70 62q11-2 21.5-3.5T419-680q32 0 61.5 10.5T533-640Zm107 520v-240h240v240h-80v-160h-80v160h-80Zm-480 0v-122q-18-5-30-19t-14-34L80-680h25q23 0 40.5 16t19.5 39l24 265h171q33 0 56.5 23.5T440-280v40h-40v120h-60v-120H220v120h-60Zm380-520Z"/>
            </svg>
            Außenbereich vorhanden
          </li>
          <li v-if="locale.cuisine">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#FF6D00">
              <path d="M360-400h80v-200h-80v200Zm-160-60q-46-23-73-66.5T100-621q0-75 51.5-127T278-800q12 0 24.5 2t24.5 5q25-41 65-64t88-23q48 0 88 23t65 64q12-3 24-5t25-2q75 0 126.5 52T860-621q0 51-27 94.5T760-460v220H200v-220Zm320 60h80v-200h-80v200Zm-240 80h400v-189l44-22q26-13 41-36.5t15-52.5q0-42-28.5-71T682-720q-11 0-20 2t-19 5l-47 13-31-52q-14-23-36.5-35.5T480-800q-26 0-48.5 12.5T395-752l-31 52-48-13q-10-2-19.5-4.5T277-720q-41 0-69 29t-28 71q0 29 15 52.5t41 36.5l44 22v189Zm-80 80h80v80h400v-80h80v160H200v-160Zm280-80Z"/>
            </svg>
            {{ locale.cuisine }}
          </li>
          <li v-if="locale.wheelchair">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#FF6D00">
              <path d="M423.5-743.5Q400-767 400-800t23.5-56.5Q447-880 480-880t56.5 23.5Q560-833 560-800t-23.5 56.5Q513-720 480-720t-56.5-23.5ZM680-80v-200H480q-33 0-56.5-23.5T400-360v-240q0-33 23.5-56.5T480-680q24 0 41.5 10.5T559-636q55 66 99.5 90.5T760-520v80q-53 0-107-23t-93-55v138h120q33 0 56.5 23.5T760-300v220h-80Zm-280 0q-83 0-141.5-58.5T200-280q0-72 45.5-127T360-476v82q-35 14-57.5 44.5T280-280q0 50 35 85t85 35q39 0 69.5-22.5T514-240h82q-14 69-69 114.5T400-80Z"/>
            </svg>
            Barrierefrei
          </li>
          <li v-if="locale.websiteLink">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#FF6D00">
              <path d="M324-111.5Q251-143 197-197t-85.5-127Q80-397 80-480t31.5-156Q143-709 197-763t127-85.5Q397-880 480-880t156 31.5Q709-817 763-763t85.5 127Q880-563 880-480t-31.5 156Q817-251 763-197t-127 85.5Q563-80 480-80t-156-31.5ZM440-162v-78q-33 0-56.5-23.5T360-320v-40L168-552q-3 18-5.5 36t-2.5 36q0 121 79.5 212T440-162Zm276-102q41-45 62.5-100.5T800-480q0-98-54.5-179T600-776v16q0 33-23.5 56.5T520-680h-80v80q0 17-11.5 28.5T400-560h-80v80h240q17 0 28.5 11.5T600-440v120h40q26 0 47 15.5t29 40.5Z"/>
            </svg>
            <a :href="locale.websiteLink" target="_blank">{{ locale.websiteLink }}</a>
          </li>
          <li v-if="locale.email">
            <svg xmlns="http://www.w3.org/2000/svg" height="24px" viewBox="0 -960 960 960" width="24px" fill="#FF6D00">
              <path d="M480-80q-83 0-156-31.5T197-197q-54-54-85.5-127T80-480q0-83 31.5-156T197-763q54-54 127-85.5T480-880q83 0 156 31.5T763-763q54 54 85.5 127T880-480v58q0 59-40.5 100.5T740-280q-35 0-66-15t-52-43q-29 29-65.5 43.5T480-280q-83 0-141.5-58.5T280-480q0-83 58.5-141.5T480-680q83 0 141.5 58.5T680-480v58q0 26 17 44t43 18q26 0 43-18t17-44v-58q0-134-93-227t-227-93q-134 0-227 93t-93 227q0 134 93 227t227 93h200v80H480Zm85-315q35-35 35-85t-35-85q-35-35-85-35t-85 35q-35 35-35 85t35 85q35 35 85 35t85-35Z"/>
            </svg>
            <a :href="'mailto:' + locale.email">{{ locale.email }}</a>
          </li>
        </ul>
      </div>
      <GoogleMapsButton :lat="locale.lat" :lon="locale.lon" class="directions-button"/>
      <SunStatusIcon :sunStatus="weatherStore.sunStatus" class="sun-status-icon"/>
      <button type="button" class="btn btn-primary mb-3">Zu Favoriten hinzufügen</button> <!--TODO: Funktionalität-->
      <AddOutsideAreaButton/>
    </div>
  </div>
</template>

<style scoped>
.card {
  background-color: #ffdeb0;
}

.card-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
}

.sun-status-icon {
  position: absolute;
  top: 0.1rem;
  left: 0;
}

.directions-button {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
}

ul {
  padding-left: 0;
}

li {
  display: flex;
  align-items: center;
  gap: 1rem;

}

li, li a, .locale-data, .locale-data-box {
  color: #292929 !important;
}

li, a {
  text-decoration-thickness: 1px;
}

a:hover {
  color: #FF6D00;
}
</style>