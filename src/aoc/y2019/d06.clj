(ns aoc.y2019.d06
  (:require
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (reduce (fn [orbits line]
                 (let [[orbited orbiter] (str/split line #"\)")]
                   (assoc orbits orbiter orbited)))
               {})))

(def count-orbits* (memoize (fn [orbits orbiter count]
                              (if-let [orbiter' (get orbits orbiter)]
                                (if (= orbiter' "COM")
                                  (inc count)
                                  (count-orbits* orbits orbiter' (inc count)))
                                count))))

(defn count-orbits [orbits orbiter]
  (count-orbits* orbits orbiter 0))

(defn part-1 [input]
  (let [orbits (parse-input input)]
    (transduce (map (partial count-orbits orbits)) + 0 (keys orbits))))

(defn transfers [orbits]
  (let [orbits (update-vals orbits hash-set)]
    (reduce (fn [m orbiter]
              (let [tfs (->> (get orbits orbiter) (remove #{"COM"}))]
                (reduce (fn [m tf]
                          (update m tf conj orbiter))
                        m
                        tfs)))
            orbits
            (keys orbits))))

(defn shortest-route [transfers [location & next-locations] location->distance]
  (if-let [destinations (get transfers location)]
    (if (contains? destinations "SAN")
      (get location->distance location)
      (let [new-locations (remove (partial contains? location->distance) destinations)
            location->distance' (reduce #(assoc %1 %2 (inc (get location->distance location)))
                                        location->distance
                                        new-locations)]
        (recur transfers (concat next-locations new-locations) location->distance')))
    (recur transfers next-locations location->distance)))

(defn part-2 [input]
  (let [orbits (parse-input input)
        where-you-at (get orbits "YOU")
        orbits (dissoc orbits "YOU")
        tfs (transfers orbits)]
    (shortest-route tfs [where-you-at] {where-you-at 0})))
