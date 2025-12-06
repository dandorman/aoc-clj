(ns aoc.y2025.d06
  (:require
    [aoc.util :as u]
    [clojure.edn :as edn]
    [clojure.string :as str]))

(def op {'* * '+ +})

(defn part-1 [input]
  (let [lines (->> input
                   str/split-lines
                   (mapv #(edn/read-string (str \[ % \]))))
        numbers (u/transpose (butlast lines))
        ops (mapv op (peek lines))]
    (->> (map #(apply %1 %2) ops numbers)
         (reduce +))))

(defn split-columns [lines]
  (let [splits (reduce (fn [splits idx]
                         (cond-> splits
                                 (apply = \space (map #(nth % idx) lines))
                                 (conj idx)))
                       [-1]
                       (range (count (first lines))))]
    (reduce (fn [cols [start end]]
              (conj cols (mapv #(subs % (inc start) (or end (count %))) lines)))
            []
            (partition-all 2 1 splits))))

(defn parse-numbers [column]
  (mapv (fn [idx]
          (->> column
               (into [] (comp (map #(nth % idx \space))
                              (remove #(= % \space))
                              (map u/char->long)))
               u/digits->long))
        (range (apply max (map count column)))))

(defn part-2 [input]
  (let [lines (->> input
                   str/split-lines
                   (into []))
        ops (mapv op (edn/read-string (str \[ (peek lines) \])))
        numbers (->> lines butlast split-columns (mapv parse-numbers))]
    (->> (map #(apply %1 %2) ops numbers)
         (reduce +))))
