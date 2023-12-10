(ns aoc.y2022.d18
  (:require
    [clojure.set :as set]
    [clojure.edn :as edn]
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (into #{}
             (map #(edn/read-string (str \[ % \]))))))

(defn neighbors [[x y z]]
  #{[(inc x) y z]
    [(dec x) y z]
    [x (inc y) z]
    [x (dec y) z]
    [x y (inc z)]
    [x y (dec z)]})

(defn adjacent-air [cubes cube]
  (-> cube
      neighbors
      (set/difference cubes)))

(defn air-pocket? [cubes cube]
  (->> cube
       (map neighbors)
       (every? cubes)))

(defn air-groups
  ([droplet air]
   (let [air-bubble (first air)]
     (air-groups droplet (disj air air-bubble) nil #{} [air-bubble])))
  ([droplet remaining groups current-group q]
   (println remaining groups current-group q)
   (if (seq remaining)
     (let [[current & others :as q] q
           nbrs (->> current neighbors (filter droplet) set)]
       (if (seq nbrs)
         (let [targets (set/intersection remaining nbrs)
               leftovers (set/difference nbrs remaining)]
           (if (seq targets)
             (recur
               droplet
               (set/difference remaining nbrs)
               groups
               (into current-group (conj leftovers current))
               (into others targets))
             (if (seq others)
               (recur
                 droplet
                 remaining
                 groups
                 (into current-group (conj leftovers current))
                 others)
               (let [next-up (first remaining)]
                 (recur
                   droplet
                   (disj remaining next-up)
                   (conj groups (into current-group (conj leftovers current)))
                   #{}
                   [next-up])))))
         (if (seq others)
           (recur
             droplet
             remaining
             groups
             (conj current-group current)
             others)
           (let [next-up (first remaining)]
             (recur
               droplet
               (disj remaining next-up)
               (conj groups (into current-group q))
               #{}
               [next-up])))))
     (conj groups (into current-group q)))))

(defn part-1 [input]
  (let [cubes (parse-input input)]
    (transduce
      (comp
        (map (partial adjacent-air cubes))
        (map count))
      +
      0
      cubes)))

(defn part-2 [input]
  (let [cubes (parse-input input)
        air (into #{}
                  (mapcat (partial adjacent-air cubes))
                  cubes)]
    (air-groups cubes air)))

(comment
  (require '[aoc.util :as u])
  ; 4450 is TOO HIGH
  (part-2 (u/input 2022 18 "example")))
