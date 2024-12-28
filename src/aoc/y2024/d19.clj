(ns aoc.y2024.d19
  (:require
    [aoc.util :as u]
    [clojure.string :as str]
    [dom-top.core :refer [loopr]]))

(defn parse-input [input]
  (let [[[towels] designs] (u/contiguous-lines input)
        towels (->> (str/split towels #",\s+")
                    (sort (fn [a b]
                            (cond
                              (< (count a) (count b))
                              -1
                              (> (count a) (count b))
                              1
                              :else
                              (compare a b))))
                    reverse
                    (into []))]
    {:towels towels
     :designs designs}))

(defn make-design [towels design]
  (loop [candidates #{design}]
    (cond
      (some empty? candidates)
      design

      (empty? candidates)
      nil

      :else
      (recur (loopr [candidates' #{}]
                    [candidate candidates
                     towel towels]
                    (if (str/starts-with? candidate towel)
                      (recur (conj candidates' (subs candidate (count towel))))
                      (recur candidates')))))))

(defn part-1 [input]
  (let [{:keys [towels designs]} (parse-input input)]
    (->> designs
         (keep (partial make-design towels))
         count)))

(def recurse-design
  (memoize
    (fn [towels design]
      (if (empty? design)
        1
        (transduce
          (keep (fn [towel]
                  (when (str/starts-with? design towel)
                    (recurse-design towels (subs design (count towel))))))
          +
          towels)))))

(defn part-2 [input]
  (let [{:keys [towels designs]} (parse-input input)]
    (transduce
      (map (partial recurse-design towels))
      +
      designs)))
