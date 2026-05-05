<script setup>

</script>

<template>
  <div class="d-flex flex-column align-items-center px-5 bg-container py-5">
    <div class="text-center pt-5 pb-2">
      <img src="@/assets/sonnenplatzerlLogo.jpg" class="rounded-circle border-0 img-thumbnail w-25" alt="...">
    </div>
    <h3 class="text-center mb-2">Erfolgreich Registriert</h3>

    <p class="text-center">melde dich an um eigene Listen zu erstellen und Pins festzulegen</p>
    <div>
      <RouterLink to="/userLogin">
        <button type="submit" class="btn btn-primary mb-3 w-100">Zurück zum Login</button>
      </RouterLink>
    </div>
  </div>
</template>