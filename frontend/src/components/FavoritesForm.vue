<script setup>

import favoritesForm from "@/components/FavoritesForm.vue";
</script>

<template>
  <!--
  <div class="container-vh-100 vw-100  d-flex flex-column align-items-center  border-dark mt-2 px-5">

    <form class="column g-3 w-100 my-4"  @submit.prevent="favoritesForm">

      Pin Name--><!--
      <div class="mb-3">
        <div class="form-floating">
          <input
              type="text"
              class="form-control"
              id="pinName"
              placeholder="Pin Bezeichnung"
              v-model="state.username"
              :class="showError(r$.username)"
              @blur="r$.username.$touch()"
          >
          <label for="username">Benutzername</label>
        </div>
        <small style="color: red" v-for="error in usernameErrors" :key="error.$uid">
          {{ error }}
        </small>
      </div>


      <!--Email-->
      <div class="form-floating mb-3">
        <input
            type="email"
            class="form-control"
            id="email"
            placeholder="Email"
            v-model="state.email"
            :class="showError(r$.email)"
            @blur="r$.email.$touch()"
        >
        <label for="email">Email</label>
        <small style="color: red" v-for="error in emailErrors" :key="error.$uid">
          {{ error }}
        </small>
      </div>

      <!--Password-->
      <div class="form-floating mb-3">
        <input
            type="password"
            class="form-control"
            id="password"
            placeholder="Passwort"
            aria-describedby="passwordHelpBlock"
            v-model="state.password"
            :class="showError(r$.password)"
            @blur="r$.password.$touch()"
        >

        <label for="password">Passwort</label>
        <small style="color: red" v-for="error in passwordErrors" :key="error.$uid">
          {{ error }}
        </small>



      </div>

      <button type="submit" class="btn btn-primary mb-3 w-100">Jetzt Registrieren</button>

    </form>


  </div>
-->
</template>

<style scoped>

</style>