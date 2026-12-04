<div align="center">
 
<img src="https://capsule-render.vercel.app/api?type=waving&color=0:2F4A28,100:7BA33F&height=220&section=header&text=Sagip%20Tanim&fontSize=70&fontColor=F5F8EC&fontAlignY=38&desc=Offline%20Crop%20Disease%20Detection&descSize=20&descAlignY=60" alt="Sagip Tanim: Offline Crop Disease Detection" width="100%">
 
🌾 **Rice** &nbsp;&nbsp; 🥥 **Coconut** &nbsp;&nbsp; 🍈 **Guava** &nbsp;&nbsp; 🍋 **Kalamansi** &nbsp;&nbsp; 🍌 **Banana**
 
[Overview](#overview) &nbsp;&bull;&nbsp; [Features](#vi-main-features) &nbsp;&bull;&nbsp; [OOP Concepts](#ix-oop-concepts-demonstrated) &nbsp;&bull;&nbsp; [How to Run](#x-instructions-for-running-the-program) &nbsp;&bull;&nbsp; [Team](#viii-team-members-and-roles)
 
</div>
 
---
 
## 🌿 Overview
 
**Sagip Tanim** is an Android application that identifies probable crop diseases from leaf photographs through on-device image analysis. It reports a confidence level and recommends appropriate actions without requiring an internet connection. It supports rice, coconut, guava, kalamansi, and banana, and was developed for OOP 101, 1st Semester AY 2026-2027.
 
<!-- To add a picture here: click this line in the GitHub editor, then drag and drop your Home screenshot -->
 
**Team:** 
 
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
- [X. Instructions for Running the Program](#-x-instructions-for-running-the-program)
- [XI. Sample Screenshots](#-xi-sample-screenshots)
- [XII. Known Limitations](#-xii-known-limitations)
- [XIII. Future Improvements](#-xiii-future-improvements)
- [XIV. Project Contributors](#-xiv-project-contributors)

</details>

---

## 🌱 I. Project Title

**Sagip Tanim: An Offline Crop Disease Detection App**

---

## 📖 II. Project Description

Sagip Tanim is a Java Android application for checking crop problems in the field. The farmer chooses a crop, then takes or picks a photo of a leaf. A detection model running on the phone identifies the most likely disease of that crop, shows its confidence level, and suggests what to do.

Past scans are saved in **History**, and a **Crop Guide** lists the crops and diseases the app knows. The app works without internet and is available in English and Tagalog.

Supported crops: **rice, coconut, guava, kalamansi, and banana.**

When the app is not sure, it says so.

---

## ⚠️ III. Problem Being Addressed

Farmers often notice crop disease late and cannot easily tell which disease it is. Experts and agriculture offices can be far away, and many farms have weak or no internet. By the time help arrives, the disease may have spread. Late or wrong treatment can reduce the harvest.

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

- **Primary:** small-scale farmers and agricultural workers in the Philippines with an Android phone (Android 7.0 or newer)
- **Secondary:** agricultural extension workers

---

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
| Settings | English or Tagalog, and credits. |

### How It Works

```mermaid
flowchart LR
    A([Scan a Crop]) --> B[Choose the crop]
    B --> C[Take or pick a photo]
    C --> D[Model checks it on the phone]
    D --> E{Result}
    E --> F[🟢 Healthy]
    E --> G[🔴 Disease found]
    E --> H[🟡 Not sure]
    E --> I[⚪ Not a recognized crop]
    F --> J[(History)]
    G --> J
```

---

## 🛠️ VII. Technologies Used

| Technology | Purpose |
|---|---|
| Java 11 | Main language |
| Android Studio and Gradle | Development and build tools |
| AndroidX and Material Components | User interface |
| ONNX Runtime for Android 1.27.0 | Runs the detection model offline |
| JSON files | Disease information and scan history |
| JUnit 4 | Unit tests |


### How a Result Is Decided

The checks are applied in this order. A photo counts as not a crop when the model says so, or when its crop score is below 50% (80% if no crop is given).

| Check | Result |
|---|---|
| The photo is judged not to be a recognized crop | ⚪ Not a recognized crop |
| The best confidence is below 70% | 🟡 Not sure |
| The best match is Healthy | 🟢 Healthy |
| Otherwise | 🔴 Disease found |

The confidence is the best match among the chosen crop's labels. It is not a measure of the model's accuracy.

---

## 👥 VIII. Team Members and Roles

| Name | Role | Main responsibilities |
|---|---|---|
| Trixie Feigh Sanchez | Project Leader | Planning, check-ins, communication with the instructor |
| Jex Maralit | Lead Programmer | Java classes, model integration, OOP implementation |
| Trixie Feigh Sanchez | System/Design Lead | Requirements, UML, class design, screens |
| Kian Sacopon | Documentation | README, testing documentation, screenshots, disease content |

Roles are not exclusive. Every member also contributes technical work.

---

## 🧩 IX. OOP Concepts Demonstrated

| Principle | Where it is used |
|---|---|
| **Abstraction** | `Crop`, `ScanResult`, and `BaseClassifier` are abstract classes. `DiseaseClassifier` and `ScanHistoryStore` are interfaces. |
| **Encapsulation** | `Diagnosis`, `ScanRecord`, and `DiseaseInfo` use private final fields with getters. `Diagnosis` keeps confidence between 0 and 1. `DiagnosisPolicy` rejects invalid thresholds. |
| **Inheritance** | `Rice`, `Coconut`, `Guava`, `Kalamansi`, and `Banana` extend `Crop`. `OnnxDiseaseClassifier` and `MockClassifier` extend `BaseClassifier`. `HealthyResult`, `DiseaseResult`, `UnsureResult`, and `NotCropResult` extend `ScanResult`. |
| **Polymorphism** | Each result type answers the same calls (such as `getColorRes()` and `isSavedToHistory()`) differently. Screens use `DiseaseClassifier` without depending on the implementation. `classify()` is also overloaded. |

 
All four pillars are applied in the Java code under `com.teamsi.cropdoctor`.
 
### 1. Encapsulation
 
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
        Arrays.asList(new Banana(), new Coconut(), new Corn(), new Rice(), new Sugarcane()));
```
 
- **Hidden storage details.** `HistoryRepository` keeps its files and limits private. Other classes use `all()`, `add()`, and `clear()`.
- **Read-only records.** `ScanRecord` and `DiseaseInfo` expose their data through getters only.
 
### 2. Inheritance
 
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
├── Corn
├── Rice
└── Sugarcane
 
BaseClassifier (abstract, implements DiseaseClassifier)
├── OnnxDiseaseClassifier   (used by the application)
└── MockClassifier          (random results for testing)
```
 
### 3. Polymorphism
 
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
 
### 4. Abstraction
 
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


### UML Class Diagram

![UML class diagram](docs/uml-class-diagram.png)


---

## 🚀 X. Instructions for Running the Program

**Requirements:** Android Studio (latest stable), Git, and an Android 7.0+ phone or emulator.

**Step 1. Clone the repository** (replace the link and folder name)

```bash
git clone [FILL IN: repository URL]
cd Sagip-Tanim
```

**Step 2. Open the folder** in Android Studio.

**Step 3. Check the model files** in `app/src/main/assets/`: `model.onnx`, `classes.json`, `diseases.json`.
Where to get `model.onnx`: [FILL IN]

**Step 4. Let Gradle sync.** Internet is needed the first time.

**Step 5. Run the app.** Press **Run**, or use the terminal with a phone connected.

Windows:

```bash
.\gradlew.bat installDebug
```

macOS or Linux:

```bash
./gradlew installDebug
```

**Run the unit tests** (on Windows, use `.\gradlew.bat test`)

```bash
./gradlew test
```

---

## 📸 XI. Sample Screenshots


---

## 🚧 XII. Known Limitations

- Model accuracy has not yet been measured on real field photos.
- Diseases that look alike can be confused.
- If the wrong crop is chosen, the app may still answer with a disease of that crop.
- The model may not reject every photo that is not a plant.
- The confidence thresholds have not been tuned on a large set of photos.
- Disease recommendations still need to be verified by an agriculturist. Status: 
- Tested on an OPPO A5i (Android 14).
  
---

## 🔭 XIII. Future Improvements

- Train the model with more field photos and better rejection of non-crop images
- Add blur detection to the photo tips
- Add reminders to re-scan a plant after treatment
- Add more crops and diseases

---

## 🤝 XIV. Project Contributors

- 

# Acknowledgments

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
- https://www.kaggle.com/datasets/gettingintoml/zambali-rice-dataset-v3-1

License: Apache License 2.0, CC BY 4.0

---
