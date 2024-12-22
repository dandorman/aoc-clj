(ns aoc.y2024.d22
  (:require
    [net.cgrand.xforms :as x]
    [clojure.math :as math]
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv ^[String] Long/parseLong)))

(def bit-mask (dec (long (math/pow 2 24))))

(defn next-secret [n]
  (let [n1 (-> n
               (bit-shift-left 6)
               (bit-xor n)
               (bit-and bit-mask))
        n2 (-> n1
               (bit-shift-right 5)
               (bit-xor n1)
               (bit-and bit-mask))
        n3 (-> n2
               (bit-shift-left 11)
               (bit-xor n2)
               (bit-and bit-mask))]
    n3))

(defn part-1 [input]
  (transduce
    (map (fn [secret]
           (->> secret
                (iterate next-secret)
                (drop 2000)
                first)))
    +
    (parse-input input)))

(defn last-digit [n]
  (mod n 10))

(def price-changes-xf
  (comp
    (map #(hash-map :secret % :bananas (last-digit %)))
    (x/partition 2 1)
    (map (fn [[prev current]]
           (assoc current :change (- (:bananas current) (:bananas prev)))))))

(def price-sequences-xf
  (comp
    (x/partition 4 1)
    (map (fn [things]
           [(mapv :change things) (:bananas (last things))]))))

(defn part-2 [input]
  (->> input
       parse-input
       (transduce
         (comp
           (map #(->> % (iterate next-secret) (take 2000)))
           (map #(reduce (fn [m [k v]]
                           (cond-> m (not (contains? m k)) (assoc k v)))
                         {}
                         (into [] (comp price-changes-xf price-sequences-xf) %))))
         (partial merge-with +))
       vals
       (apply max)))
