(ns aoc.y2025.d05
  (:require
    [aoc.util :as u]
    [clojure.string :as str]))

(defn parse-range [range]
  (mapv ^[String] Long/parseLong (str/split range #"-")))

(defn parse-input [input]
  (let [[ranges ingredients] (u/contiguous-lines input)
        ranges (map parse-range ranges)
        ingredients (map ^[String] Long/parseLong ingredients)]
    {:ranges ranges :ingredients ingredients}))

(defn fresh? [ranges ingredient]
  (some (fn [[start end]] (<= start ingredient end)) ranges))

(defn part-1 [input]
  (let [{:keys [ranges ingredients]} (parse-input input)]
    (count (filter (partial fresh? ranges) ingredients))))

(defn combine-ranges [ranges]
  (loop [ranges (set ranges)]
    (if-let [[a b] (some (fn [[start end :as range]]
                           (let [others (disj ranges range)]
                             (some (fn [[other-start :as other]]
                                     (when (<= start other-start end)
                                       [range other]))
                                   others)))
                         ranges)]
      (let [c [(first a) (max (peek a) (peek b))]]
        (recur (-> ranges (disj a b) (conj c))))
      ranges)))

(defn part-2 [input]
  (let [{:keys [ranges]} (parse-input input)]
    (->> ranges
         combine-ranges
         (transduce (map (fn [[start end]] (inc (- end start)))) +))))
