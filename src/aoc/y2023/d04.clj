(ns aoc.y2023.d04
  (:require
    [clojure.edn :as edn]
    [clojure.math :as math]
    [clojure.set :as set]
    [clojure.string :as str]))

(defn parse-card [card]
  (let [[_ winners numbers] (re-matches #"Card\s+\d+:\s+(.+)\s+\|\s+(.+)" card)
        winners (edn/read-string (format "#{%s}" winners))
        numbers (edn/read-string (format "#{%s}" numbers))]
    [winners numbers]))

(defn parse-input [input]
  (into []
        (map parse-card)
        (str/split-lines input)))

(defn score-card [[winners numbers]]
  (let [winning-numbers (set/intersection winners numbers)]
    (if (pos? (count winning-numbers))
      (math/round (math/pow 2 (dec (count winning-numbers))))
      0)))

(defn part-1 [input]
  (let [cards (parse-input input)]
    (transduce (map score-card) + cards)))

(defn part-2 [input]
  (let [cards (parse-input input)
        indexed-cards (map conj cards (range))]
    (loop [[[winners numbers idx] & rst] indexed-cards
           card-counts (vec (repeat (count cards) 1))]
      (if (empty? rst)
        (reduce + card-counts)
        (let [winning-count (count (set/intersection winners numbers))]
          (if (pos? winning-count)
            (let [card-counts (reduce (fn [counts idx']
                                        (let [factor (nth card-counts idx)]
                                          (update counts idx' + factor)))
                                      card-counts
                                      (range (inc idx) (inc (+ idx winning-count))))]
              (recur rst card-counts))
            (recur rst card-counts)))))))
