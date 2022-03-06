(ns aoc.y2020.d21
  (:require [aoc.y2020.utils :as u]
            [clojure.set :as set]
            [clojure.string :as str]))

(defn parse-line [line]
  (let [[_ ingredients allergens] (re-matches #"^(.+) \(contains (.+)\)$" line)
        ingredients (str/split ingredients #"\s+")
        allergens (str/split allergens #",\s+")]
    (reduce (fn [m allergen]
              (assoc m allergen ingredients))
            {}
            allergens)))

(defn suspects [allergen->ingredients]
  (let [allergen->empty-vec (zipmap (mapcat keys allergen->ingredients) (repeat []))
        allergen->ingredient-lists (apply merge-with conj allergen->empty-vec allergen->ingredients)
        allergen->ingredient-set (u/map-vals (partial map set) allergen->ingredient-lists)]
    (u/map-vals (partial apply set/intersection) allergen->ingredient-set)))

(defn part-1 [input]
  (let [allergen->ingredients (map parse-line input)
        allergen->suspects (suspects allergen->ingredients)
        ingredients (mapcat (comp first vals) allergen->ingredients)
        suspects (apply set/union (vals allergen->suspects))]
    (->> ingredients (remove suspects) count)))

(defn part-2 [input]
  (let [allergen->ingredients (map parse-line input)
        allergen->suspects (suspects allergen->ingredients)
        allergen->culprit (loop [allergen->suspects allergen->suspects
                                 allergen->culprit (sorted-map)]
                            (if (empty? allergen->suspects)
                              allergen->culprit
                              (let [[allergen culprit] (some (fn [[allergen suspect]]
                                                               (when (= 1 (count suspect)) [allergen suspect]))
                                                             allergen->suspects)
                                    culprit (first culprit)]
                                (recur
                                  (->> (dissoc allergen->suspects allergen)
                                       (u/map-vals #(disj % culprit)))
                                  (assoc allergen->culprit allergen culprit)))))]
    (str/join \, (vals allergen->culprit))))
