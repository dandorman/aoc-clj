(ns aoc.y2020.d07
  (:require [clojure.string :as str]))

(defn color-keyword [s]
  (-> s (str/replace #" " "-") keyword))

(defn parse-inner-bags [s]
  (let [inner-bags (str/split s #",\s*")]
    (reduce (fn [color->num inner-bag]
              (if-let [[_ num color] (re-matches #"^(\d+) (.*) bags?\.?$" inner-bag)]
                (let [num (Long/parseLong num)
                      color (color-keyword color)]
                  (assoc color->num color num))))
            nil
            inner-bags)))

(defn parse-rule [line]
  (let [[_ color contained] (re-matches #"^\s*(.*) bags contain (.*)$" line)
        color (color-keyword color)
        contained (parse-inner-bags contained)]
    [color contained]))

(defn parse-rules [input]
  (->> input
       (map parse-rule)
       (into {})))

(defn rule-includes-color? [rules target color]
  (when-let [sub-rules (get rules color)]
    (or
      (contains? sub-rules target)
      (some (partial rule-includes-color? rules target) (keys sub-rules)))))

(defn part-1 [input]
  (let [rules (parse-rules input)]
    (->> rules
         keys
         (filter (partial rule-includes-color? rules :shiny-gold))
         count)))

(defn count-bags [rules color]
  (if-let [inner-rules (get rules color)]
    (reduce-kv (fn [bags inner-color num]
                 (let [inner-bags (count-bags rules inner-color)]
                   (+ bags num (* num inner-bags))))
               0
               inner-rules)
    0))

(defn part-2 [input]
  (let [rules (parse-rules input)]
    (count-bags rules :shiny-gold)))
