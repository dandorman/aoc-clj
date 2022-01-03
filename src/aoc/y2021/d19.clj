(ns aoc.y2021.d19
  (:require [clojure.edn :as edn]
            [clojure.math.combinatorics :as combo]
            [clojure.set :as set]
            [clojure.string :as str]))

(defn keyset [m]
  (-> m keys set))

(defn parse-scanner [lines]
  (when-not (= 1 (count lines))
    (->> lines
         (into (sorted-map)
               (comp
                 (drop 1)
                 (map #(edn/read-string (str \[ % \])))
                 (map-indexed (fn [i [x y z]] [i {:x x :y y :z z}])))))))

(defn parse-input [input]
  (->> input
       str/split-lines
       (partition-by empty?)
       (keep parse-scanner)
       (into [])))

(defn dist [a b]
  {:x (- (:x b) (:x a))
   :y (- (:y b) (:y a))
   :z (- (:z b) (:z a))})

(defn add-points [a b]
  (merge-with + a b))

(defn abs [n] (Math/abs n))

(defn mag [{:keys [x y z]}]
  {:x (abs x)
   :y (abs y)
   :z (abs z)})

(defn pairs [s]
  (combo/combinations s 2))

(defn index-scanner [beacons]
  (let [pairs (pairs beacons)
        indexes (reduce (fn [m [[i1 p1] [i2 p2]]]
                          (let [vertex (-> (dist p1 p2) mag vals set)]
                            (-> m
                              (assoc-in [:edges vertex] #{i1 i2})
                              (assoc-in [:graph i1 vertex] i2)
                              (assoc-in [:graph i2 vertex] i1))))
                        {}
                        pairs)]
    (assoc indexes :points beacons)))

(defn edges [s]
  (-> s :edges keyset))

(defn common-edges [s1 s2]
  (set/intersection (edges s1) (edges s2)))

(defn common-beacons [s1 s2]
  (let [edges (common-edges s1 s2)]
    (transduce (map #(get-in s1 [:edges %]))
               set/union
               edges)))

(defn triangulation-edges [scanner edges beacons]
  (some (fn [beacon]
          (let [outbound-vertexes (-> scanner
                                      (get-in [:graph beacon])
                                      keyset)
                common-outbound (set/intersection edges outbound-vertexes)]
            (when (<= (count common-outbound))
              (take 3 common-outbound))))
        beacons))

(defn triangulated-beacon [s edges]
  (->> edges
       (map #(get-in s [:edges %]))
       (reduce set/intersection)
       first))

(defn beacon+beacon [s1 s2 edges]
  [(triangulated-beacon s1 edges)
   (triangulated-beacon s2 edges)])

(defn edge+edge [s1 s2 edges]
  (let [[ba1-idx bb1-idx] (beacon+beacon s1 s2 edges)
        ba1 (get-in s1 [:points ba1-idx])
        ba2-idx (get-in s1 [:graph ba1-idx (first edges)])
        ba2 (get-in s1 [:points ba2-idx])
        bb1 (get-in s2 [:points bb1-idx])
        bb2-idx (get-in s2 [:graph bb1-idx (first edges)])
        bb2 (get-in s2 [:points bb2-idx])]
    [(dist ba1 ba2)
     (dist bb1 bb2)]))

(defn rotate [axis1 axis2 p]
  (-> p
      (assoc axis1 (- (axis2 p)))
      (assoc axis2 (axis1 p))))

(defn rotate-n [axis1 axis2 n p]
  (->> p
       (iterate (partial rotate axis1 axis2))
       (drop n)
       first))

(defn mirror [axis p]
  (update p axis -))

(def mirror-x (partial mirror :x))
(def mirror-y (partial mirror :y))
(def mirror-z (partial mirror :z))

(def flips [identity mirror-x mirror-y mirror-z])

(defn spin [p [x y z w]]
  (->> p
       (rotate-n :x :y x)
       (rotate-n :y :z y)
       (rotate-n :x :z z)
       ((nth flips w))))

(defn find-rotation [p1 p2]
  (first
    (for [a (range 4)
          b (range 4)
          c (range 4)
          d (range 4)
          :let [x (first (drop a (iterate (partial rotate :x :y) p2)))
                y (first (drop b (iterate (partial rotate :y :z) x)))
                z (first (drop c (iterate (partial rotate :x :z) y)))
                w ((nth flips d) z)]
          :when (= w p1)]
      [a b c d])))

; unused, but useful for debugging rotations
(defn rotations [p]
  (distinct
    (for [a (range 4)
          b (range 4)
          c (range 4)
          d flips
          :let [x (first (drop a (iterate (partial rotate :x :y) p)))
                y (first (drop b (iterate (partial rotate :y :z) x)))
                z (first (drop c (iterate (partial rotate :x :z) y)))
                w (d z)]]
      w)))

(defn translate [scanner rotation offset]
  (update scanner :points (fn [points]
                            (reduce-kv (fn [p idx point]
                                         (assoc p idx (add-points (spin point rotation) offset)))
                                       {}
                                       points))))

(defn process-target [scanner target]
  (let [edges (common-edges scanner target)
        beacons (common-beacons scanner target)
        tri-edges (triangulation-edges scanner edges beacons)
        [scanner-beacon-idx target-beacon-idx] (beacon+beacon scanner target tri-edges)
        scanner-beacon (get-in scanner [:points scanner-beacon-idx])
        target-beacon (get-in target [:points target-beacon-idx])
        [scanner-edge target-edge] (edge+edge scanner target tri-edges)
        rot (find-rotation scanner-edge target-edge)
        offset (dist (spin target-beacon rot) scanner-beacon)
        target' (translate target rot offset)]
    [target (assoc target' :offset offset)]))

(defn find-targets [scanner scanners]
  (filter #(<= 12 (count (common-beacons scanner %))) scanners))

(defn solve [input with-scanned]
  (let [all-scanners (map index-scanner (parse-input input))]
    (loop [scanners #{(first all-scanners)}
           remaining (set (rest all-scanners))
           scanned scanners]
      (if (empty? remaining)
        (with-scanned scanned)
        (let [state (reduce (fn [state scanner]
                              (reduce (fn [state target]
                                        (let [[old new] (process-target scanner target)]
                                          (-> state
                                              (update :remaining disj old)
                                              (update :scanners conj new)
                                              (update :scanned conj new))))
                                      state
                                      (find-targets scanner (:remaining state))))
                            {:remaining remaining
                             :scanners  #{}
                             :scanned (into scanned scanners)}
                            scanners)]
          (recur (:scanners state) (:remaining state) (:scanned state)))))))

(defn part-1 [input]
  (solve input #(->> %
                     (map (comp set vals :points))
                     (reduce set/union)
                     count)))

(defn part-2 [input]
  (solve input (fn [scanned]
                 (let [offsets (map (comp #(or % {:x 0 :y 0 :z 0}) :offset) scanned)
                       offset-edges (pairs offsets)
                       distance-points (map (comp mag (partial apply dist)) offset-edges)]
                   (->> distance-points
                        (map #(reduce + (vals %)))
                        sort
                        last)))))
