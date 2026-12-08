# ReceiptVault

**English** · [Ελληνικά](#ελληνικά)

An Android app for keeping your receipts and warranties in one place, offline.

- 📷 Photograph a receipt and keep it with its store, amount, category and date
- ⏰ Get a reminder 15 days before a warranty expires
- 📦 Export all receipts and photos to one ZIP file, and import it on another phone
- 🔒 No account, no ads, no tracking, no internet permission: your data stays on your phone
- 🇬🇧 English and 🇬🇷 Greek

<!-- Screenshots: put PNGs in docs/screenshots/ and uncomment
<p>
  <img src="docs/screenshots/list.png" width="250">
  <img src="docs/screenshots/add.png" width="250">
  <img src="docs/screenshots/detail.png" width="250">
</p>
-->

## Install

Requires Android 8.0 or newer.

1. Open the [latest release](../../releases/latest) on your phone and download `ReceiptVault-vX.Y.Z.apk`.
2. Open the downloaded file. Android will ask you to allow installs from your browser or file manager: allow it for this one install.
3. Open ReceiptVault and allow notifications if you want warranty reminders.

To get updates automatically, add this repository's URL to [Obtainium](https://github.com/ImranR98/Obtainium).

Every release also has a `.sha256` file, so you can check that the APK you downloaded is the one that was built here.

### Reminders not arriving?

Some phones (Xiaomi, Samsung, Huawei, OnePlus and others) stop background apps to save battery.
If warranty reminders do not appear, open *Settings → Apps → ReceiptVault → Battery* and choose *Unrestricted* (the name varies by phone).

### Backing up your data

ReceiptVault does not upload anything to the cloud. Use **⋮ → Export backup** to save a ZIP with all your receipts and photos,
and keep it somewhere safe. **⋮ → Import backup** adds the receipts from such a file; receipts you already have are skipped.

## Privacy

See [PRIVACY.md](PRIVACY.md). In short: the app collects nothing and sends nothing anywhere.

## Build from source

1. Open the project in the latest stable Android Studio.
2. Let Gradle sync, then *Run* on an emulator or a phone.

The debug build installs as a separate app (`io.github.panos994.receiptvault.debug`), so it can sit next to the released one.

### Release builds

Release APKs are built and signed by GitHub Actions when a `vX.Y.Z` tag is pushed
(see [.github/workflows/android.yml](.github/workflows/android.yml)).
To build a signed release locally, create `keystore.properties` in the project root (it is git-ignored):

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=receiptvault
keyPassword=...
```

then run `./gradlew assembleRelease`.

## Contributing

Bug reports and pull requests are welcome. Please open an issue first for larger changes.

## License

[Apache License 2.0](LICENSE)

---

## Ελληνικά

Εφαρμογή Android για αποδείξεις και εγγυήσεις, εντελώς offline.

- 📷 Φωτογράφισε την απόδειξη και κράτα κατάστημα, ποσό, κατηγορία και ημερομηνία
- ⏰ Υπενθύμιση 15 ημέρες πριν λήξει μια εγγύηση
- 📦 Εξαγωγή όλων των αποδείξεων και φωτογραφιών σε ένα ZIP και εισαγωγή σε άλλο κινητό
- 🔒 Χωρίς λογαριασμό, διαφημίσεις ή tracking, χωρίς πρόσβαση στο internet: τα δεδομένα μένουν στο κινητό σου

### Εγκατάσταση

Απαιτείται Android 8.0 ή νεότερο.

1. Άνοιξε από το κινητό το [τελευταίο release](../../releases/latest) και κατέβασε το `ReceiptVault-vX.Y.Z.apk`.
2. Άνοιξε το αρχείο. Το Android θα ζητήσει άδεια εγκατάστασης από τον browser ή τη διαχείριση αρχείων: επίτρεψέ την.
3. Άνοιξε το ReceiptVault και επίτρεψε τις ειδοποιήσεις για να λαμβάνεις υπενθυμίσεις εγγύησης.

Για αυτόματες ενημερώσεις, πρόσθεσε το URL του repository στο [Obtainium](https://github.com/ImranR98/Obtainium).

**Δεν έρχονται υπενθυμίσεις;** Σε κάποια κινητά η εξοικονόμηση μπαταρίας σταματάει τις εφαρμογές στο παρασκήνιο.
Πήγαινε *Ρυθμίσεις → Εφαρμογές → ReceiptVault → Μπαταρία* και επίλεξε *Χωρίς περιορισμούς*.

**Αντίγραφο ασφαλείας:** τίποτα δεν ανεβαίνει στο cloud. Από το **⋮ → Εξαγωγή αντιγράφου** αποθηκεύεις ένα ZIP
με όλες τις αποδείξεις, και με το **⋮ → Εισαγωγή αντιγράφου** τις φέρνεις πίσω (οι διπλότυπες παραλείπονται).
