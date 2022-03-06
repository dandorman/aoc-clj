(ns aoc.y2020.d16
  (:require [clojure.edn :as edn]
            [clojure.set :as set]
            [clojure.string :as str]))

(defn numset [start end]
  (into #{} (range start (inc end))))

(defn parse-category [input]
  (let [[_ name & ranges] (re-matches #"(.+): (\d+)-(\d+) or (\d+)-(\d+)" input)
        [a1 a2 b1 b2] (map #(Long/parseLong %) ranges)
        a (numset a1 a2)
        b (numset b1 b2)]
    [name (set/union a b)]))

(defn parse-categories [input]
  (->> input
       str/split-lines
       (map parse-category)
       (into {})))

(defn parse-ticket [input]
  (edn/read-string (str "[" input "]")))

(defn parse-tickets [input]
  (->> input
       str/split-lines
       (drop 1)
       (map parse-ticket)))

(defn parse [input]
  (let [[categories my-ticket tickets] (str/split input #"\n\n")]
    [(parse-categories categories)
     (first (parse-tickets my-ticket))
     (parse-tickets tickets)]))

(defn part-1 [input]
  (let [[categories _ tickets] (parse input)
        valid-numbers (apply set/union (vals categories))]
    (->> tickets
         flatten
         (remove valid-numbers)
         (reduce +))))

(def example2 "class: 0-1 or 4-19
row: 0-5 or 8-19
seat: 0-13 or 16-19

your ticket:
11,12,13

nearby tickets:
3,9,18
15,1,5
5,14,9")

(defn valid-ticket? [valid-number? ticket]
  (every? valid-number? ticket))

(defn category-indexes [categories tickets]
  (let [ticket-fields (mapv #(into #{} %) (apply map vector tickets))]
    (->> ticket-fields
         (map-indexed (fn [idx ticket-field]
                        [(->> categories
                              (filter (fn [[_ numbers]] (set/superset? numbers ticket-field)))
                              (map first)
                              (into #{}))
                         idx]))
         (sort-by (comp count first))
         (reduce (fn [indexes [names idx]]
                   (let [name (first (set/difference names (-> indexes keys set)))]
                     (assoc indexes name idx)))
                 {}))))

(defn part-2 [input]
  (let [[categories my-ticket tickets] (parse input)
        valid-numbers (apply set/union (vals categories))
        tickets (filter #(valid-ticket? valid-numbers %) tickets)
        indexes (category-indexes categories tickets)
        departure-keys (filter #(str/starts-with? % "departure") (keys categories))
        departure-entries (select-keys indexes departure-keys)]
    (->> departure-entries
         vals
         (map #(nth my-ticket %))
         (reduce *))))

(comment
  (def example2 (str/join \newline ["class: 0-1 or 4-19"
                                    "row: 0-5 or 8-19"
                                    "seat: 0-13 or 16-19"
                                    ""
                                    "your ticket:"
                                    "11,12,13"
                                    ""
                                    "nearby tickets:"
                                    "3,9,18"
                                    "15,1,5"
                                    "5,14,9"])))
