<script setup>
import {useRegle} from "@regle/core";
import {  between,required, email, minLength, maxLength,  numeric, withMessage } from '@regle/rules';
import { reactive, ref } from 'vue';
import { useUserStore } from '@/stores/user.js';
import { useRoute, useRouter } from 'vue-router';


const submitted = ref(false);
const userStore = useUserStore();
const router = useRouter();


const formData = {
  userInput: ref(''),
  password: ref('')
};

const rules = {
  userInput: {
    required
  },
  password: {
    required
  }
};

const { r$ } = useRegle(formData, rules, {lazy : true});


const userLoginForm = async () => {
  const {valid, data} = await r$.$validate();
  submitted.value = true;
  if (valid) {
    const user = {
      userInput: formData.userInput.value,
      password: formData.password.value
    };
    console.log(user);
    await userStore.loginUser(user);
    await router.push("/"); //weiteres auf favoriten listen pushen

  }
}
</script>

<template>
  <div class="container-vh-100 vw-100  d-flex flex-column align-items-center  border-dark mt-2 px-5">

    <form class="column g-3 w-100 my-4" @submit.prevent="userLoginForm">
      <div class="form-floating mb-3">
        <input type="text" class="form-control" id="userInput" placeholder="BenutzernameOrEmail" v-model="r$.$value.userInput">
        <label for="userInput">Benutzername oder Email</label>
        <template v-if="submitted">
          <small v-for="error in r$.userInput.$errors" :key="error">{{ error }}</small>
        </template>
      </div>
      <div class="form-floating mb-3">
        <input type="password" class="form-control" id="password" placeholder="Passwort" aria-describedby="passwordHelpBlock" v-model="r$.$value.password">
        <label for="password">Passwort</label>
        <div id="passwordHelpBlock" class="form-text">
          <small>
            Passwort vergessen?
          </small>
          <template v-if="submitted">
            <small v-for="error in r$.password.$errors" :key="error">{{ error }}</small>
          </template>
        </div>
      </div>
      <div>
        <button type="submit" class="btn btn-primary mb-3 w-100">Login</button>
      </div>
    </form>
  </div>




</template>
<style scoped></style>