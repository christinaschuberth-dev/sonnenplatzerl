<script setup>
import {useRegle} from "@regle/core";
import {  between,required, email, minLength, maxLength,  numeric, withMessage } from '@regle/rules';
import {computed, reactive, ref} from 'vue';
import { useUserStore } from '@/stores/user.js';
import { useRouter } from 'vue-router';


const submitted = ref(false);
const loginError = ref(false);
const userStore = useUserStore();
const router = useRouter();


const state = reactive({
  userInput: '',
  password: ''
});

const rules = {
  userInput: {
    required
  },
  password: {
    required
  }
};

const { r$ } = useRegle(state, rules, {lazy : true});

function showError(field) {
  if (!field || !field.$dirty) return ''; //return an empty string which won't give a class -> therefore errors won't be shown as soon as page is reloaded
  if (field.$pending) return ''; //still waiting for the server message
  if (field.$invalid) return 'is-invalid';//if every (if) has been checked return is the field valid or not
}

const userInputErrors = computed(() => r$.userInput.$silentErrors);
const passwordErrors = computed(() => r$.password.$silentErrors);


const userLoginForm = async () => {
  const {valid, data} = await r$.$validate();
  submitted.value = true;
  if (valid) {
    const user = {
      userInput: state.userInput,
      password: state.password
    };
    await userStore.loginUser(user);
    if(userStore.jwt != null) {
      if (userStore.role === 'ROLE_ADMIN') {
        await router.push("/admin");
      } else {
        await router.push("/favorites"); //weiteres auf favoriten listen pushen
      }
    } else {
      loginError.value = true;
    }

  }
}
</script>

<template>
  <div class="container-vh-100 vw-100  d-flex flex-column align-items-center  border-dark mt-2 px-5 container-width">

    <form class="column g-3 w-100 my-4" @submit.prevent="userLoginForm">
      <div class="form-floating mb-3">
        <input
            type="text"
            class="form-control"
            id="userInput"
            placeholder="BenutzernameOrEmail"
            v-model="state.userInput"
            :class="showError(r$.userInput)"
            @blur="r$.userInput.$touch()"
        >
        <label for="userInput">Benutzername oder Email</label>
        <small style="color: red" v-for="error in userInputErrors" :key="error.$uid">
          {{ error }}
        </small>
      </div>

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
        <template v-if="loginError">
          <small style="color: red"  class="mb-3">E-Mail, Benutzername oder Passwort ist falsch</small>
        </template>
      </div>

      <div>
        <button type="submit" class="btn btn-form mb-3 w-100">Login</button>
      </div>
    </form>
  </div>




</template>
<style scoped></style>