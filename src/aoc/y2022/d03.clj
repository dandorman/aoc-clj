(ns aoc.y2022.d03
  (:require
    [clojure.set :as set]
    [clojure.string :as str]
    [net.cgrand.xforms :as x]))

(defn ->compartments [line]
  {:pre [(even? (count line))]}
  (->> line
       (split-at (/ (count line) 2))
       (map (partial into #{}))))

(defn char-map [c offset]
  (->> (int c)
       (iterate inc)
       (take 26)
       (into {} (map-indexed (fn [i x] [(char x) (+ i offset)])))))

(def item->priority (merge (char-map \a 1) (char-map \A 27)))

(defn shared-item [rucksacks]
  (let [items (apply set/intersection rucksacks)]
    (assert (= 1 (count items)) "more than 1 common item")
    (first items)))

(defn part-1 [input]
  (->> input
       str/split-lines
       (transduce
         (comp
           (map ->compartments)
           (map shared-item)
           (map item->priority))
         +)))

(defn part-2 [input]
  (->> input
       str/split-lines
       (transduce
         (comp
           (map set)
           (x/partition 3)
           (map shared-item)
           (map item->priority))
         +)))
