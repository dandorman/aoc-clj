(ns aoc.y2020.d04
  (:require [clojure.set :as set]
            [clojure.spec.alpha :as s]
            [clojure.string :as str]))

(defn ->passport [lines]
  (->> lines
       (mapcat #(str/split % #"\s+"))
       (map #(str/split % #":"))
       (map (fn [[k v]] [(keyword k) v]))
       (into {})))

(defn ->passports [lines]
  (->> lines
       (partition-by (partial = ""))
       (remove #{[""]})
       (map ->passport)))

(def required-fields #{:byr :iyr :eyr :hgt :hcl :ecl :pid})

(defn solve [pred lines]
  (->> lines
       ->passports
       (filter pred)
       count))

(defn has-required-fields? [passport]
  (set/subset? required-fields (-> passport keys set)))

(def part-1 (partial solve has-required-fields?))

(defn between? [min max] #(<= min (Long/parseLong %) max))

(defn valid-year? [min max]
  (s/and string? (partial re-find #"^\d{4}$") (between? min max)))

; birth year
(s/def ::byr (valid-year? 1920 2002))
; issue year
(s/def ::iyr (valid-year? 2010 2020))
; expiration year
(s/def ::eyr (valid-year? 2020 2030))

(defn valid-height? [unit min max]
  (let [pattern (re-pattern (str "^(\\d+)" (name unit) "$"))
        twixt? (between? min max)]
    #(when-let [[_ value] (re-matches pattern %)] (twixt? value))))

; height
(s/def ::hgt (s/and string?
                    (s/or :cm (valid-height? :cm 150 193)
                          :in (valid-height? :in 59 76))))

; hair color
(s/def ::hcl (s/and string? (partial re-find #"^#[0-9a-f]{6}$")))

; eye color
(s/def ::ecl #{"amb" "blu" "brn" "gry" "grn" "hzl" "oth"})

; passport ID
(s/def ::pid (s/and string? (partial re-find #"^\d{9}$")))

(s/def ::passport (s/keys :req-un [::byr ::iyr ::eyr ::hgt ::hcl ::ecl ::pid]))

(def part-2 (partial solve (partial s/valid? ::passport)))
