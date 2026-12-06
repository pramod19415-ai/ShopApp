# Mobile shop ordering app (Customer app + Seller app)

Two Android apps in one project, both on Firebase:

- **customer** (com.shop.customer): sign in with phone number, browse products, product details, buy with UPI or Cash on Delivery, see my orders.
- **seller** (com.shop.seller): shop owner signs in, adds/edits/removes products with photos, sets the delivery area (PIN codes), sees and updates orders, gets an alert when a new order arrives.
- **core**: code shared by both apps.

I could not compile or run this project where I wrote it, so the first build may show a small error. If it does, copy the error message back to Claude and it will be fixed.

## Step 1: Firebase (free plan is enough for testing)

1. Go to console.firebase.google.com, **Add project**, give it a name, turn Google Analytics off.
2. **Build > Authentication > Get started > Sign-in method > Phone > Enable > Save**.
   Under **Phone numbers for testing**, add +91 99999 99999 with code 123456.
   Real SMS codes need the paid Blaze plan, so use this test number first.
3. Click the Android icon (Add app). Register **com.shop.customer** and paste these two fingerprints when asked (add them in Project settings > Your apps if you skip it):
   - SHA-1: 95:AB:73:39:36:5E:9E:13:38:37:98:4C:89:74:B3:97:F8:6C:2E:06
   - SHA-256: E0:87:4A:42:E8:3B:27:D9:05:3B:78:1F:EE:B4:5A:5F:18:B8:87:AE:ED:38:BA:1D:DD:79:3E:38:B9:C5:28:1C
4. Add a second Android app **com.shop.seller** with the same two fingerprints.
5. Download **google-services.json** and put a copy in **both** the customer/ folder and the seller/ folder.
6. **Build > Firestore Database > Create database**. Pick a location near you (for India: asia-south1), start in **production mode**.
7. In Firestore open the **Rules** tab, delete everything, paste the whole content of **firestore.rules** from this project, and press **Publish**.

## Step 2: Build the APKs

**Option A: GitHub builds it for you (no Android Studio needed)**
1. Create a **private** repository on github.com and upload everything in this folder (including google-services.json in customer/ and seller/, and the hidden .github folder).
2. Open the **Actions** tab > **Build APKs** > **Run workflow**. Wait a few minutes.
3. Open the finished run, download the **shop-apks** file at the bottom, unzip it, and copy the two .apk files to your phone to install.

**Option B: Android Studio**
1. Open this folder in Android Studio and wait for Gradle sync.
2. Connect your phone (USB debugging on), pick **customer** or **seller** at the top, press Run.

## Step 3: First use

1. Open the **Seller app** first and sign in. The first number that signs in becomes the shop owner; nobody else can use the Seller app.
2. Seller app > **Shop and delivery area**: enter shop name, address, phone, UPI ID and the PIN codes you deliver to. Save.
3. Seller app > **Products** > Add product (photo, price, stock).
4. Open the **Customer app**, sign in, and buy something.

## Good to know

- Photos are shrunk and saved inside Firestore. Firebase Storage now needs the paid Blaze plan, so this keeps everything free.
- The seller gets order alerts while the Seller app is open or recently used. Alerts when the app is fully closed need Cloud Functions (paid Blaze plan).
- UPI opens the customer's UPI app with the amount filled in. UPI apps do not always report back reliably, so the seller should check the payment in the UPI app and can press **Mark paid**.
- The shared debug.keystore is only for testing. Before putting the apps on Google Play, create your own release key.
