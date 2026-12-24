from enum import Enum


class AdType(str, Enum):
    LOST_MY_PET = "lostMyPet"
    FOUND_A_PET = "foundAPet"


class AdStatus(str, Enum):
    LOST = "lost"
    FOUND = "found"


class Gender(str, Enum):
    MALE = "male"
    FEMALE = "female"
    UNKNOWN = "unknown"


class PetType(str, Enum):
    CAT = "cat"
    DOG = "dog"
    PARROT = "parrot"
    OTHER = "other"


class PetSize(str, Enum):
    SMALL = "small"
    MEDIUM = "medium"
    BIG = "big"


class Color(str, Enum):
    BROWN = "brown"
    GREEN = "green"
    RED = "red"
    WHITE = "white"
    GRAY = "gray"
    BLUE = "blue"
    YELLOW = "yellow"
    ORANGE = "orange"
    BLACK = "black"
    PINK = "pink"


class Breed(str, Enum):
    NO_BREED = "noBreed"
    DOG_AUSTRALIAN_SHEPHERD = "dogAustralianShepherd"
    DOG_BEAGLE = "dogBeagle"
    DOG_BOXER = "dogBoxer"
    DOG_BULLDOG = "dogBulldog"
    DOG_CHIHUAHUA = "dogChihuahua"
    DOG_CORGI = "dogCorgi"
    DOG_DACHSHUND = "dogDachshund"
    DOG_DOBERMAN = "dogDoberman"
    DOG_GERMAN_SHEPHERD = "dogGermanShepherd"
    DOG_GERMAN_WIREHAIRED_POINTER = "dogGermanWirehairedPointer"
    DOG_GOLDEN_POODLE = "dogGoldenPoodle"
    DOG_GOLDEN_RETRIEVER = "dogGoldenRetriever"
    DOG_HUSKY = "dogHusky"
    DOG_LABRADOR = "dogLabrador"
    DOG_PUG = "dogPug"
    DOG_ROTTWEILER = "dogRottweiler"
    DOG_SHIH_TZU = "dogShihTzu"
    DOG_SPANIEL = "dogSpaniel"
    DOG_YORK = "dogYork"
    DOG_POODLE = "dogPoodle"
    CAT_ABYSSINIAN = "catAbyssinian"
    CAT_AMERICAN_SHORTHAIR = "catAmericanShorthair"
    CAT_BENGAL = "catBengal"
    CAT_BRITISH_SHORTHAIR = "catBritishShorthair"
    CAT_CORNISH_REX = "catCornishRex"
    CAT_EXOTIC_SHORTHAIR = "catExoticShorthair"
    CAT_MAINE_COON = "catMaineCoon"
    CAT_PERSIAN = "catPersian"
    CAT_RAGDOLL = "catRagdoll"
    CAT_RUSSIAN_BLUE = "catRussianBlue"
    CAT_SCOTTISH_FOLD = "catScottishFold"
    CAT_SELKIRK_REX = "catSelkirkRex"
    CAT_SIAMESE = "catSiamese"
    CAT_SPHYNX = "catSphynx"
    CAT_TURKISH_ANGORA = "catTurkishAngora"
