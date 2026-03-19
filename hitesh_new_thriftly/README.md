# Thriftly for Shoes 👟

A mobile-first Android app to **buy and sell second-hand shoes** — built with Java + XML and powered by Firebase.

---

## 📁 Project Structure

```
hitesh_new_thriftly/
├── app/
│   ├── build.gradle                    # App-level dependencies
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/thriftly/shoes/
│       │   ├── models/                 # User, Product, Order, Review, CartItem
│       │   ├── utils/                  # FirebaseAuthHelper, FirestoreHelper, StorageHelper
│       │   ├── adapters/               # ProductAdapter, CartAdapter, OrderAdapter, ReviewAdapter
│       │   ├── fragments/              # HomeFragment, ExploreFragment, SellFragment, OrdersFragment, ProfileFragment
│       │   ├── SplashActivity.java
│       │   ├── LoginActivity.java
│       │   ├── SignupActivity.java
│       │   ├── MainActivity.java
│       │   ├── ProductDetailActivity.java
│       │   ├── CartActivity.java
│       │   └── AdminActivity.java
│       └── res/
│           ├── layout/                 # All XML layouts
│           ├── values/                 # colors, strings, themes
│           ├── drawable/               # Vector icons, backgrounds
│           └── menu/                   # bottom_nav_menu.xml
├── build.gradle                        # Project-level
├── settings.gradle
├── firestore.rules                     # Firestore security rules
└── storage.rules                       # Firebase Storage security rules
```

---

## 🔥 Step 1: Firebase Project Setup

### 1.1 Create Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **Add Project** → Name it `Thriftly` → Continue
3. Disable Google Analytics (optional) → **Create Project**

### 1.2 Register Android App
1. In your Firebase project → **Add App** → Android
2. Android package name: `com.thriftly.shoes`
3. App nickname: `Thriftly`
4. Click **Register App**
5. **Download `google-services.json`**
6. Copy it into: `app/google-services.json`

### 1.3 Enable Firebase Services
In the Firebase Console:
- **Authentication** → Sign-in method → Enable **Email/Password**
- **Firestore Database** → Create database → Start in **Test Mode** (switch to production rules later)
- **Storage** → Get started → Start in **Test Mode**

### 1.4 Deploy Security Rules
After initial testing, apply production rules:
- Copy `firestore.rules` content → Firestore Console → Rules tab → Publish
- Copy `storage.rules` content → Storage Console → Rules tab → Publish

---

## 🗄️ Step 2: Firestore Database Structure

Thriftly uses these Firestore collections (auto-created when data is written):

| Collection | Document ID | Fields |
|---|---|---|
| `users` | `{userId}` | name, email, isAdmin |
| `products` | auto | name, brand, size, price, condition, imageUrl, sellerId, sellerName, description, timestamp |
| `orders` | auto | userId, productId, productName, totalPrice, status, timestamp |
| `reviews` | auto | userId, userName, productId, rating, comment |
| `carts/{userId}/items` | `{productId}` | productId, name, imageUrl, price, brand, size |

### Making a User Admin
To grant admin access to a user:
1. Go to Firestore Console → `users` collection
2. Open the user's document
3. Add field: `isAdmin` → Boolean → `true`

---

## 🛠️ Step 3: Open in Android Studio

1. Open **Android Studio**
2. **File → Open** → Select the `hitesh_new_thriftly` folder
3. Wait for Gradle sync to complete (downloads all dependencies)
4. Ensure `google-services.json` is in the `app/` directory

---

## ▶️ Step 4: Run the App

### On Emulator
1. **Tools → AVD Manager** → Create Virtual Device
2. Select a phone (e.g., Pixel 4) → API 33 → Finish
3. Click the ▶️ **Run** button

### On Physical Device
1. Enable **Developer Options** on your phone
2. Enable **USB Debugging**
3. Connect via USB → Click ▶️ **Run**

### App Flow
```
Launch → Splash (1.5s) → Login/Signup
  └─ Main (Bottom Nav):
       Home     → Browse all shoes in a 2-column grid
       Sell     → Upload image + fill form → Firebase Storage + Firestore
       Orders   → View your placed orders
       Profile  → See name/email, Logout, Admin Panel (if admin)

Tap any product → Product Detail
  └─ Add to Cart → Cart → Place Order
  └─ Buy Now → Direct order
  └─ Write Review → Star rating + comment dialog
```

---

## 📦 Step 5: Build APK

### Debug APK (for testing)
```bash
# In Android Studio Terminal:
gradlew assembleDebug
```
APK location: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK (for distribution)
1. **Build → Generate Signed Bundle/APK**
2. Choose **APK** → Create a new keystore
3. Fill keystore details → **Next → Release → Finish**

APK location: `app/build/outputs/apk/release/app-release.apk`

---

## 🔐 Security Rules Summary

| Resource | Read | Write |
|---|---|---|
| Products | Everyone | Authenticated users (seller or admin to delete) |
| Orders | Order owner only | Authenticated users |
| Reviews | Everyone | Authenticated users (author to edit/delete) |
| Cart | Owner only | Owner only |

---

## 🧪 Testing Checklist

- [ ] Signup with name/email/password → Profile created in Firestore
- [ ] Login → Redirected to Home
- [ ] Upload shoe with image → Product appears in Home feed
- [ ] Tap product → Details page opens
- [ ] Add to Cart → Appears in Cart
- [ ] Place Order → Shows in Orders tab
- [ ] Write Review → Appears on product page
- [ ] Logout → Redirected to Login
- [ ] Admin: delete product → Removed from feed

---

## ⚡ Performance Tips

- Images are loaded with **Glide** (automatic caching + disk cache)
- Firestore query uses `.get()` for one-time fetch (offline cache enabled by default)
- `minSdk 21` ensures support for ~99% of Android devices
- `MultiDex` enabled for low-end device compatibility
