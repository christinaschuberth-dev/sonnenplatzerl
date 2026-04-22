<script setup>
</script>
<template>

  <div class="d-flex flex-column mb-3 align-items-center justify-content-center min-vh-100">
    <div class="text-center">
      <img src="@/assets/sonnenplatzerlLogo.jpg" class="rounded img-thumbnail w-25" alt="...">
    </div>
    <div>
      <h3>Jetzt Registrieren</h3>
    </div>
    <form class="column g-3 w-75">
      <div class="mb-3">
        <input type="text" class="form-control" id="benutzername" placeholder="Benutzername">
      </div>
      <div class="mb-3">
        <input type="text" class="form-control" id="email" placeholder="Email">
      </div>
      <div class="mb-3">
        <input type="password" class="form-control" id="passwort" placeholder="Passwort" aria-describedby="passwordHelpBlock">
        <div id="passwordHelpBlock" class="form-text">
          <small>
            Your password must be 8-20 characters long, contain letters and numbers, and must not contain spaces, special characters, or emoji.
          </small>
        </div>
      </div>
      <div class="col-auto">
        <button type="submit" class="btn btn-primary mb-3 w-100">Jetzt Registrieren</button>
      </div>
    </form>
  </div>
</template>
<style scoped></style>