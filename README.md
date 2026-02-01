# TuThor

## Start the Application

### Backend

1. Start the database using `docker compose up -d` in the main directory.
2. Run gradle task `:server:clean`.
3. Run gradle task `:server:build`.
4. Create the swagger documentation using `./gradlew :server:buildOpenApi`. If you want to test protected routes in swagger, you need to add the following code block to `open-api.json` in the build directory.
```    
"security": [
  {
    "bearerAuth": []
  }
],
```
5. Run `Application.kt` to start the server.

### Frontend

1. Run `adb reverse tcp:8080 tcp:8080` when testing on local hardware.
2. Run `composeApp` to start the frontend.

## Testdata

### Test users

`string` is the password for all test users.

- Alice Freeman alice.f@stud.thm.de 
- Bob Builder bob.b@stud.thm.de 
- Charlie Root charlie.r@uni-giessen.de 
- Diana Prince diana.p@uni-marburg.de 
- Edward Norton ed.n@stud.thm.de

Some users have free sessions or sessions which are already booked by other test users. 
They also have different skills and modules selected.
Other test user do not have any TuThor data. They only search teachers but do not teach.

## List of known bugs

- Orientation of profile image is wrong after upload when using 3:4 format. 4:3 and other formats work normally. Did not fix because could not find a working solution. Tried with coil first, but coil could not reach our server. Then tried to find an own solution with BitmapFactory, but were not succesful.  
- Sessions can have a later start time than end time. This was kept in on purpose to allow for nighttime sessions.  
- A single user can create multiple overlapping sessions for themselves. This will be used for creating group sessions later.