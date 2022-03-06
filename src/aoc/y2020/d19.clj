(ns aoc.y2020.d19
  (:require [clojure.string :as str]
            [instaparse.core :as insta]))

(defn first-number [rule]
  (let [num (re-find #"\d+" rule)]
    (Long/parseLong num)))

(defn part-1 [input]
  (let [[rules strings] (str/split input #"\n\n")
        rules (->> rules str/split-lines (sort-by first-number) (str/join \newline))
        parser (insta/parser rules)
        strings (str/split-lines strings)]
    (->> strings
         (map (partial insta/parses parser))
         (filter seq)
         count)))

(defn part-2 [input]
  (let [[rules strings] (str/split input #"\n\n")
        rules (->> rules str/split-lines (sort-by first-number) (into []))
        rules (-> rules
                  (assoc 8 "8: 42 | 42 8")
                  (assoc 11 "11: 42 31 | 42 11 31"))
        parser (insta/parser (str/join \newline rules))
        strings (str/split-lines strings)]
    (->> strings
         (map (partial insta/parses parser))
         (filter seq)
         count)))
