<script setup>
import {useRegle} from "@regle/core";
import {  between,required, email, minLength, maxLength, regex, withMessage } from '@regle/rules';
import { reactive, ref, computed } from 'vue';
import { useUserStore } from '@/stores/user.js';
import { useRoute, useRouter } from 'vue-router';


const submitted = ref(false);
const userStore = useUserStore();
const router = useRouter();

const state = reactive({
  username: '',
  email: '',
  password: ''
})

const rules = {
  username: {
    required,
    noAtAllowed: withMessage(regex(/^[^@]*$/), "Username cannot contain @")
  },
  email: {
    required,
    email
  },
  password: {
    required,
    minLength: minLength(8),
    maxLength: maxLength(20),
    format: withMessage(
        regex(/^(?=.*[a-zA-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?])\S+$/),
        "Passwort muss Buchstaben, Zahlen und Sonderzeichen enthalten und darf keine Leerzeichen haben"
    )
  }
};

function showError(field) {
  if (!field || !field.$dirty) return ''; //return an empty string which won't give a class -> therefore errors won't be shown as soon as page is reloaded
  if (field.$pending) return ''; //still waiting for the server message
  return field.$invalid ? 'is-invalid' : 'is-valid'; //if every (if) has been checked return is the field valid or not
}

const { r$ } = useRegle(state, rules, {lazy : true});

const usernameErrors = computed(() => r$.username.$silentErrors);
const emailErrors = computed(() => r$.email.$silentErrors);
const passwordErrors = computed(() => r$.password.$silentErrors);

const userRegisterForm = async () => {
  const {valid, data} = await r$.$validate();
  console.log(r$.password.$errors)

  submitted.value = true;

  if (valid) {
    const user = {
      username: state.username,
      email: state.email,
      password: state.password
    };
    await userStore.createUser(user);
    r$.$reset();
    await router.push('/registerAccepted');
    }
}
</script>

<template>
  <div class="container-vh-100 vw-100  d-flex flex-column align-items-center  border-dark mt-2 px-5 container-width">

    <form class="column g-3 w-100 my-4"  @submit.prevent="userRegisterForm">

      <!--Username-->
      <div class="mb-3">
        <div class="form-floating">
          <input
              type="text"
              class="form-control"
              id="username"
              placeholder="Benutzername"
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

      <button type="submit" class="btn btn-form mb-3 w-100">Jetzt Registrieren</button>

    </form>


  </div>




</template>
<style scoped></style>