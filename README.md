<div align="center">

<img width="6000" height="1875" alt="headersagiptanim" src="https://github.com/user-attachments/assets/ae787901-0928-4ec1-8dfe-ab61b96e7350" />


<p>
  
 <strong>*SUPPORTED CROPS*</strong><br>
  🌾 Rice &nbsp;&bull;&nbsp; 🥥 Coconut &nbsp;&bull;&nbsp; 🍈 Guava &nbsp;&bull;&nbsp; 🍋 Kalamansi &nbsp;&bull;&nbsp; 🍌 Banana
</p>

[![Overview](https://img.shields.io/badge/Overview-24292F?style=for-the-badge&logo=bookstack&logoColor=7BA33F)](#-overview)
[![Features](https://img.shields.io/badge/Features-24292F?style=for-the-badge&logo=sparkles&logoColor=7BA33F)](#-vi-main-features)
[![OOP Concepts](https://img.shields.io/badge/OOP_&_Java-24292F?style=for-the-badge&logo=openjdk&logoColor=7BA33F)](#-ix-oop-and-java-concepts-demonstrated)
[![Download](https://img.shields.io/badge/Download_APK-2F4A28?style=for-the-badge&logo=android&logoColor=white)](https://github.com/trixiefeigh/Sagip-Tanim-Offline-Crop-Disease-Detection/releases/download/v1.0.0/sagip_tanim.apk)
[![Team](https://img.shields.io/badge/Team-24292F?style=for-the-badge&logo=github&logoColor=7BA33F)](#-viii-team-members-and-roles)
 
</div>
 
---

<a id="overview"></a>
## 🌿 Overview
 
**Sagip Tanim** is an Android application that identifies probable crop diseases from leaf photographs through on-device image analysis. It reports a confidence level and recommends appropriate actions without requiring an internet connection. It supports rice, coconut, guava, kalamansi, and banana, and was developed for OOP 101, 1st Semester AY 2026-2027.
 
<!-- To add a picture here: click this line in the GitHub editor, then drag and drop your Home screenshot -->
 
> Sagip Tanim provides preliminary guidance and does not replace a professional diagnosis. For serious outbreaks, consult the local agriculture office.
 
---
 
<details>
  
<summary><b>Contents</b></summary>

- [I. Project Title](#-i-project-title)
- [II. Project Description](#-ii-project-description)
- [III. Problem Being Addressed](#️-iii-problem-being-addressed)
- [IV. Project Objectives](#-iv-project-objectives)
- [V. Target Users](#-v-target-users)
- [VI. Main Features](#-vi-main-features)
- [VII. Technologies Used](#️-vii-technologies-used)
- [VIII. Team Members and Roles](#-viii-team-members-and-roles)
- [IX. OOP Concepts Demonstrated](#-ix-oop-concepts-demonstrated)
- [X. Application](#-x-application)
- [XI. Sample Screenshots](#-xi-sample-screenshots)
- [XII. Known Limitations](#-xii-known-limitations)
- [XIII. Future Improvements](#-xiii-future-improvements)
- [XIV. Acknowledgements](#-xiv-acknowledgements)

</details>

---

## 🌱 I. Project Title

**Sagip Tanim: An Offline Crop Disease Detection App**

---

## 📖 II. Project Description

Sagip Tanim is a Java Android application for checking crop problems in the field. The farmer chooses a crop, then takes or picks a photo of a leaf. A detection model running on the phone identifies the most likely disease of that crop, shows its confidence level, and suggests what to do.

Past scans are saved in **History**, and a **Crop Guide** lists the crops and diseases the app knows. The app works without internet and is available in English and Filipino.

Supported crops: **rice, coconut, guava, kalamansi, and banana.**

When the app is not sure, it says so.

---

## ⚠️ III. Problem Being Addressed

Farmers often struggle to identify crop diseases due to limited access to experts, reliable information, and internet connectivity. Poor identification may lead to incorrect treatment and reduced harvests. Sagip Tanim provides offline disease identification through leaf photographs and suggested actions.

---

## 🎯 IV. Project Objectives

**General objective:** To develop a Java Android application that identifies the likely disease of a crop from a leaf photo and suggests actions, without internet, using object-oriented design.

**Specific objectives:**

1. Identify likely diseases of rice, coconut, guava, kalamansi, and banana.
2. Show each result with a confidence level, and say "Not sure" when it is too low.
3. Give the description, symptoms, and suggested actions.
4. Keep an offline scan history and a crop and disease guide.
5. Apply abstraction, encapsulation, inheritance, and polymorphism where they fit the problem.
6. Test the application and document its results and limitations.

---

## 👩‍🌾 V. Target Users

- **Primary:** Small-scale farmers and agricultural workers in the Philippines with an Android phone (Android 7.0 or newer)
- **Secondary:** Agricultural extension workers, gardeners, and plant enthusiasts.

---

<a id="overview"></a>
## ✨ VI. Main Features

| Feature | Description |
|---|---|
| Crop selection | The farmer chooses the crop before scanning, which avoids confusion between crops. |
| Camera or gallery | Take a new photo or use an existing one. |
| Offline detection | An ONNX model runs on the phone. |
| Color-coded result | Healthy, disease found, not sure, or not a recognized crop. |
| Confidence level | Shows how strongly the model favors the result. |
| Suggested actions | Information and recommendations for each disease. |
| Photo tips | Warns about dark, too bright, or small photos. |
| History | Saved scans with photos and dates, stored on the phone. |
| Crop Guide | Lists the crops and their diseases. |
| Settings | English or Filipino, and credits. |

### How It Works

<p align="center">
  <img src="https://github.com/user-attachments/assets/d0a940d4-4ec1-43b8-8c2e-dd5d4c1a079d" width="100%" alt="Project Flowchart">
</p>

---

## 🛠️ VII. Technologies Used

> Sagip Tanim has no server. **Backend** means the logic and AI that run on the phone, and **Frontend** means the screens the farmer sees.

### ⚙️ Backend (on-device)

![Java](https://img.shields.io/badge/Java-11-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![ONNX Runtime](https://img.shields.io/badge/ONNX_Runtime-1.27.0-005CED?style=flat-square&logo=onnx&logoColor=white)
![PyTorch](https://img.shields.io/badge/PyTorch-timm-EE4C2C?style=flat-square&logo=pytorch&logoColor=white)
![JSON](https://img.shields.io/badge/JSON-storage-000000?style=flat-square&logo=json&logoColor=white)

### 📱 Frontend (user interface)

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Material Components](https://img.shields.io/badge/Material_Components-Material_3-757575?style=flat-square&logo=materialdesign&logoColor=white)
![XML](https://img.shields.io/badge/XML-layouts-0060AC?style=flat-square)
![Java](https://img.shields.io/badge/Java-Activities-ED8B00?style=flat-square&logo=openjdk&logoColor=white)

### 🧰 Development Tools

![Android Studio](https://img.shields.io/badge/Android_Studio-IDE-3DDC84?style=flat-square&logo=androidstudio&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-build-02303A?style=flat-square&logo=gradle&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-4-25A162?style=flat-square&logo=junit5&logoColor=white)
![GitHub](https://img.shields.io/badge/GitHub-repository-181717?style=flat-square&logo=github&logoColor=white)

| Layer | Category | Tool | Used for |
|---|---|---|---|
| **Backend** | Language | Java 11 | App logic and the OOP classes |
| | On-device AI | ONNX Runtime for Android 1.27.0 | Runs the detection model without internet |
| | Model | EfficientNet-B2 (PyTorch, timm), exported to ONNX | Crop and disease classification |
| | Data storage | JSON files | Disease information and scan history |
| | Image handling | Android Bitmap, AndroidX ExifInterface | Loading photos and fixing their rotation |
| **Frontend** | Screens | Java Activities and XML layouts | Home, Scan, Result, History, Crop Guide, Disease Detail, Settings |
| | UI components | AndroidX AppCompat, Material Components (Material 3) | Buttons, cards, chips, progress bars |
| | Design | Custom green theme, Jost font | Look and feel of the app |
| | Languages | Android string resources | English and Filipino |
| **Tools** | IDE | Android Studio | Writing, running, and debugging the app |
| | Build | Gradle | Building the app and managing libraries |
| | Testing | JUnit 4 | Unit tests |
| | Version control | Git and GitHub | Sharing and storing the code |

### How a Result Is Decided

The checks are applied in this order. A photo counts as not a crop when the model says so, or when its crop score is below 50% (80% if no crop is given).

| Check | Result |
|---|---|
| The photo is judged not to be a recognized crop | ⚪ Not a recognized crop |
| The best confidence is below 70% | 🟡 Not sure |
| The best match is Healthy | 🟢 Healthy |
| Otherwise | 🔴 Disease found |

The confidence is the best match among the chosen crop's labels. It is not a measure of the model's accuracy.

## 👥 VIII. Team Members and Roles

| Name | Role | Main responsibilities |
|---|---|---|
| Jex Maralit | Model Lead | Crop selection, planning, model training and ONNX integration, OOP implementation support, suggesting app features |
| Kian Sacopon | Documentation | README, UML, testing documentation, screenshots, disease content, Java programming support |
| Trixie Feigh Sanchez | Project Leader, Lead Programmer, System/Design Lead | Planning, check-ins, Java classes, OOP implementation, class and system design, screens |

Roles are not exclusive. Every member also contributes technical work.

---
<a id="overview"></a>
## 🧩 IX. OOP and Java Concepts Demonstrated

| Principle | How It Is Used in Sagip Tanim |
|---|---|
| *User Input and Output* | The farmer picks a crop (or Auto) and takes or chooses a leaf photo. The app produces a result (Healthy, Disease found, Not sure, or Not a recognized crop) with a confidence level, the description, symptoms, and suggested actions. Scans are also saved in History. |
| *Control Structures* | `if/else` decides the result in `ResultActivity` (not a crop, not sure, healthy, or disease). `switch` selects the status color and message per result and fixes photo orientation. `for` and `while` loops go through labels, scores, and records. |
| *Input Validation* | The crop chips require one choice (`selectionRequired`), so the farmer can never scan without a selection. A photo is only processed if the camera or gallery actually returned one (`ok && cameraUri != null`, `uri != null`). A missing or unreadable photo shows an error message, and a photo that is not a crop is rejected as "Not a recognized crop". Results below 80% confidence or crop score are shown as "Not sure" and not saved. `Diagnosis` limits confidence to 0 to 1, and clearing History asks for confirmation first. |
| *Classes and Objects* | Classes such as `Crop`, `Diagnosis`, `DiseaseInfo`, `ScanRecord`, `DiseaseRepository`, and `HistoryRepository` represent the main components of the app. Objects are created from these classes to hold crops, model results, disease information, and saved scans. |
| *Methods* | Methods define the operations of the app, such as classifying a leaf photo (`classify()`), ranking the results (`rank()`), loading disease information (`find()`), saving and clearing scan history (`add()`, `clear()`), and getting a crop's photo tip (`getPhotoTipRes()`). |
| *Encapsulation* | `Diagnosis`, `ScanRecord`, and `DiseaseInfo` keep their data in `private final` fields with getters. `Diagnosis` keeps confidence between 0 and 1, while `CropRegistry` and `HistoryRepository` hide their internal list and files. |
| *Inheritance* | The crop classes `Banana`, `Calamansi`, `Coconut`, `Guava`, and `Rice` inherit from the `Crop` parent class. `OnnxDiseaseClassifier` and `MockClassifier` inherit shared classification behavior from `BaseClassifier`. |
| *Polymorphism* | Each crop subclass provides its own `getDisplayNameRes()` and `getPhotoTipRes()`, and the Crop Guide works with the common `Crop` type. Screens use `DiseaseClassifier` without knowing which classifier is behind it. `rank()` is overridden and `classify()` is overloaded. |
| *Abstraction* | `Crop` and `BaseClassifier` are abstract classes, and `DiseaseClassifier` is an interface that states what any classifier can do. `BaseClassifier` fixes the common steps while each subclass defines how scores are produced with `predict()`. |
| *Enums and Nested Classes* | The enum `State` represents the four results: Healthy, Disease found, Not sure, and Not a recognized crop. Nested classes such as `Outcome` in `ResultActivity` and `Step` in `TourOverlay` group data used only by their parent class. |
| *Constructors, Static and Final* | `Diagnosis` chains its constructors with `this(...)`. Constants such as `MAX_RECORDS` and the 80% thresholds are `static final`. Utility classes (`Ui`, `Anim`, `ImageUtils`, `AssetPhotos`) are `final` with private constructors, so they cannot be extended or created. |
| *Exception Handling* | `try/catch`, multi-catch, `throws`, and try-with-resources handle missing photos, unreadable files, and invalid JSON. If a photo cannot be read, the result screen shows an error message instead of crashing. |
| *Data Handling* | Arrays such as `float[]` for the model's scores and `String[]` for label parts, and generic collections such as `List<Diagnosis>`, `List<Crop>`, `List<ScanRecord>`, and `Map<String, Float>` hold results, crops, and history. Sorting uses `Collections.sort` and lambda comparators. |

 
All four pillars are applied in the Java code under `com.teamsi.cropdoctor`.


### 1. Abstraction
 
> Show what something does and hide how it does it.
 
- **Interface.** `DiseaseClassifier` states what a classifier can do.
 
```java
public interface DiseaseClassifier {
    List<Diagnosis> classify(Bitmap image, int topK);
    List<Diagnosis> classify(Bitmap image, int topK, String cropFilter);
    void close();
}
```
 
- **Abstract classifier.** `BaseClassifier` handles ranking, while each subclass defines how scores are produced.
 
```java
protected abstract float[] predict(Bitmap image);
```
 
- **Abstract crop.** `Crop` defines what every crop must provide.
 
```java
public abstract int getDisplayNameRes();
public abstract int getPhotoTipRes();
```
```
Crop (abstract)
├── Rice
├── Coconut
├── Guava
├── Kalamansi
└── Banana

BaseClassifier (abstract, implements DiseaseClassifier)
├── OnnxDiseaseClassifier
└── MockClassifier

ScanResult (abstract)
├── HealthyResult
├── DiseaseResult
├── UnsureResult
└── NotCropResult
```
 
### 2. Encapsulation
 
> Keep the data and the rules that protect it inside one class.
 
- **Validated values.** `Diagnosis` keeps its fields `private final` and limits every confidence value to the range 0 to 1.
 
```java
private final float confidence;
private final float cropConfidence;
...
this.confidence = Math.max(0f, Math.min(1f, confidence));
this.cropConfidence = Math.max(0f, Math.min(1f, cropConfidence));
...
public float getConfidence() { return confidence; }
```
 
- **Protected list of crops.** `CropRegistry` hides its list and prevents other classes from changing it.
 
```java
private static final List<Crop> CROPS = Collections.unmodifiableList(
        Arrays.asList(new Banana(), new Coconut(), new Guava(), new Rice(), new Calamansi()));
```
 
- **Hidden storage details.** `HistoryRepository` keeps its files and limits private. Other classes use `all()`, `add()`, and `clear()`.
- **Read-only records.** `ScanRecord` and `DiseaseInfo` expose their data through getters only.
 
### 3. Inheritance
 
> Share what is common in a parent and specialize in the child.
 
- **Crops.** Each crop extends the abstract class `Crop` and reuses `getName()`.
 
```java
public class Rice extends Crop {
    public Rice() { super("Rice"); }
 
    @Override
    public int getDisplayNameRes() { return R.string.crop_rice; }
 
    @Override
    public int getPhotoTipRes() { return R.string.tip_rice; }
}
```
 
- **Classifiers.** `OnnxDiseaseClassifier` and `MockClassifier` extend `BaseClassifier` and reuse its `classify()` and `rankWithinCrop()` methods.
 
```
Crop (abstract)
├── Banana
├── Coconut
├── Guava
├── Rice
└── Calamansi
 
BaseClassifier (abstract, implements DiseaseClassifier)
├── OnnxDiseaseClassifier   (used by the application)
└── MockClassifier          (random results for testing)
```
 
### 4. Polymorphism
 
> One call, many behaviors.
 
- **Each crop gives its own photo tip.** The Crop Guide makes the same call for any crop.
 
```java
((TextView) tip.findViewById(R.id.infoBody)).setText(getString(crop.getPhotoTipRes()));
```
 
- **Overriding.** `BaseClassifier` provides a default `rank()`. `OnnxDiseaseClassifier` overrides it to select the crop first and then the diseases within that crop.
 
```java
@Override
protected List<Diagnosis> rank(float[] p, int topK) {
```
 
- **Interchangeable classifiers.** The result screen uses the interface type, so the classifier can be replaced without changing the screen.
 
```java
DiseaseClassifier classifier = ClassifierProvider.get(this);
List<Diagnosis> top = classifier.classify(bmp, 3, cropFilter);
```
 
- **Overloading.** `classify(image, topK)` and `classify(image, topK, cropFilter)` share a name but accept different parameters.
 
### UML Class Diagram

![UML class diagram](01_uml_class_diagram.png)


---

## 🚀 X. Application

Download: https://github.com/trixiefeigh/Sagip-Tanim-Offline-Crop-Disease-Detection/releases

## 📸 XI. Sample Screenshots

<div align="center">
  <img src="https://github.com/user-attachments/assets/38c4bfc6-b7de-4dc3-9f47-b4f0602b9d41" width="18%" />
  <img src="https://github.com/user-attachments/assets/f12e4aae-3db0-44c7-a31e-f7b66fd9c4e3" width="18%" />
  <img src="https://github.com/user-attachments/assets/703b374b-6e75-4f9e-abef-5e0d62c7432f" width="18%" />
  <img src="https://github.com/user-attachments/assets/03cb98bf-b9e5-492a-abf4-ced54e99de86" width="18%" />
  <img src="https://github.com/user-attachments/assets/e1cce564-14a4-4f3c-bc99-ed4bab569057" width="18%" />
</div>

---

## 🚧 XII. Known Limitations

- Model accuracy has not yet been measured on real field photos.
- Diseases that look alike can be confused.
- If the wrong crop is chosen, the app may still answer with a disease of that crop.
- The model may not reject every photo that is not a plant.
- The confidence thresholds have not been tuned on a large set of photos.
- Disease recommendations still need to be verified by an agriculturist. 
- Tested on an OPPO A5i (Android 14).
- Limited training datasets may affect detection accuracy.
- Limited crop selection.
  
---

## 🔭 XIII. Future Improvements

- Train the model with more field photos and better accuracy
- Add blur detection to the photo tips
- Add reminders to re-scan a plant after treatment
- Add more crops and diseases

---

## 🤝 XIV. Acknowledgements

## Training Model
This project utilizes the open-source PyTorch Image Models
(timm) library
developed by Hugging Face.

The library provides pretrained deep-learning architectures, including
EfficientNet-B2, which serves as the foundation for our crop disease
detection and classification model.

We gratefully acknowledge the original developers and contributors for
their work and contributions to the open-source community.

Original Repository: https://github.com/huggingface/pytorch-image-models

License: Apache License 2.0

### Modifications

The original library is used as a foundation for this project. The model
configuration, training, fine-tuning, and crop disease classification
workflows have been adapted for our specific application.

All original work and components remain credited to their respective
authors and contributors. Please refer to the original repository and
its license for applicable attribution and usage requirements.

## Datasets
- https://universe.roboflow.com/calamansi-disease/calamansi-leaves/dataset/2
- https://www.kaggle.com/datasets/shuvokumarbasak4004/guava-leaf-disease-dataset-gldd?resource=download
- https://universe.roboflow.com/banana-al4eq/banana-leaf-disease-qesr2/dataset/2/images
- https://www.kaggle.com/datasets/nagabushan/coconut-tree-disease-dataset

License: CC BY 4.0

- https://www.kaggle.com/datasets/gettingintoml/zambali-rice-dataset-v3-1

## Our Instructor

We sincerely thank our OOP 101 instructor, **Prof. Glenn Guinoban**, for the guidance, feedback, and encouragement throughout the 1st Semester AY 2026-2027. The lessons on abstraction, encapsulation, inheritance, and polymorphism shaped how Sagip Tanim was designed and built, and the project requirements pushed us to turn those concepts into a working application for farmers.

License: Apache License 2.0
