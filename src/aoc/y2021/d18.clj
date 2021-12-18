(ns aoc.y2021.d18
  (:require [clojure.edn :as edn]
            [clojure.math.combinatorics :as combo]
            [clojure.walk :as walk]
            [clojure.zip :as zip]))

(defn parse-input [input]
  (edn/read-string (str \[ input \])))

(defn exploded? [sfn]
  (-> sfn meta :exploded?))

(defn split? [sfn]
  (-> sfn meta :split?))

(defn add-in [sfn path side amt]
  (if (vector? (get-in sfn path))
    (add-in sfn (conj path side) side amt)
    (update-in sfn path + amt)))

(defn explode* [path entire-num]
  (if (= 4 (count path))
    (let [num (get-in entire-num path)
          side (peek path)
          opposite ({0 1 1 0} side)
          other-path (loop [path' path]
                       (when (seq path')
                         (if (= opposite (peek path'))
                           (conj (pop path') side)
                           (recur (pop path')))))]
      (-> entire-num
          (assoc-in path 0)
          (add-in (conj (pop path) opposite) side (get num opposite))
          (cond-> other-path (add-in other-path opposite (get num side)))
          (vary-meta assoc :exploded? true)))
    (let [[left right] (get-in entire-num path)]
      (if (vector? left)
        (let [entire-num' (explode* (conj path 0) entire-num)]
          (if (exploded? entire-num')
            entire-num'
            (if (vector? right)
              (explode* (conj path 1) entire-num)
              entire-num')))
        (if (vector? right)
          (explode* (conj path 1) entire-num)
          entire-num)))))

(defn explode [num]
  (explode* [] (vary-meta num dissoc :exploded?)))

(defn split [num]
  (let [done? (atom false)
        num (walk/prewalk (fn [x]
                            (if (and (not @done?)
                                     (number? x)
                                     (< 9 x))
                              (do
                                (swap! done? not)
                                [(quot x 2) (- x (quot x 2))])
                              x))
                          num)]
    (cond-> num @done? (vary-meta assoc :split? true))))

(defn sfreduce [num]
  (let [num (-> num
                (vary-meta dissoc :exploded? :split?)
                explode)]
    (if (exploded? num)
      (recur num)
      (let [num (split num)]
        (if (split? num)
          (recur num)
          num)))))

(defn add [a b]
  (sfreduce [a b]))

(defn magnitude [num]
  (walk/postwalk #(if (vector? %) (+ (* 3 (first %)) (* 2 (second %))) %) num))

(defn part-1 [input]
  (->> input
       parse-input
       (reduce add)
       magnitude))

(defn part-2 [input]
  (let [sfns (parse-input input)
        pairs (combo/permuted-combinations sfns 2)
        magnitudes (map (fn [[a b]] (magnitude (add a b))) pairs)]
    (apply max magnitudes)))

(require '[clojure.zip :as zip])

(defn edit-left [loc val]
  (if-let [l (zip/left loc)]
    (loop [l l]
      (let [node (zip/node l)]
        (if (number? node)
          (zip/edit l + val)
          (recur (-> l zip/down zip/rightmost)))))
    (if-let [u (zip/up loc)]
      (recur u val)
      loc)))

(defn edit-right [loc val]
  (if-let [r (zip/right loc)]
    (loop [r r]
      (let [node (zip/node r)]
        (if (number? node)
          (zip/edit r + val)
          (recur (-> r zip/down zip/leftmost)))))
    (if-let [u (zip/up loc)]
      (recur u val)
      loc)))

(defn explode2
  "An experimental version using zippers that doesn't quite work with real data"
  [v]
  (if-let [loc (->> v
                    zip/vector-zip
                    (iterate zip/next)
                    (take-while (complement zip/end?))
                    (filter (comp vector? zip/node))
                    (filter (fn [z]
                              (loop [z (zip/up z)
                                     depth 0]
                                (if z
                                  (recur (zip/up z) (inc depth))
                                  (< 3 depth)))))
                    first)]
   (let [[left right] (zip/node loc)
         loc (zip/replace loc 0)
         loc (if (zip/right loc)
               (-> loc zip/right (zip/edit + right) zip/left (edit-left left))
               loc)
         loc (if (zip/left loc)
               (-> loc zip/left (zip/edit + left) zip/right (edit-right right))
               loc)]
     (vary-meta (zip/root loc) assoc :exploded? true))
   v))
